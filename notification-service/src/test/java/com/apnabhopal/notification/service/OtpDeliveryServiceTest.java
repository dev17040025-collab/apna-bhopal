package com.apnabhopal.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

import com.apnabhopal.notification.delivery.OtpChannel;
import com.apnabhopal.notification.delivery.OtpDeliveryException;
import com.apnabhopal.notification.delivery.OtpDeliveryProvider;
import com.apnabhopal.notification.ratelimit.RateLimiter;
import com.apnabhopal.notification.resilience.CircuitBreaker;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

/**
 * Unit tests for the OTP delivery service's orchestration rules.
 *
 * <p>The provider, rate limiter, and circuit breaker are mocked so each test can drive one
 * branch and verify its side effects without network access or waiting for a real cooldown.
 * Tests cover normalized inputs, early rejection, retry outcomes, and breaker notifications.
 * The helper configures two attempts with zero backoff to keep retry scenarios deterministic.
 */
@ExtendWith(MockitoExtension.class)
class OtpDeliveryServiceTest {

    /** Mock delivery implementation; tests verify whether it is called and how many times. */
    @Mock
    private OtpDeliveryProvider provider;

    /** Mock limiter used to allow or deny destination/IP requests for a chosen scenario. */
    @Mock
    private RateLimiter rateLimiter;

    /** Mock breaker used to model admission and verify success/failure reporting. */
    @Mock
    private CircuitBreaker breaker;

    /**
     * Covers a successful email delivery with input normalization and both rate-limit checks.
     *
     * <p>Arrange: the provider supports email, both destination and IP quotas allow the call,
     * and the breaker admits it. Act: send padded mixed-case email and IP values. Assert: the
     * result identifies the provider, delivery receives normalized values, and the breaker is
     * notified of success. This documents the successful order from validation through delivery.
     */
    @Test
    void normalizesDestinationAndAppliesDestinationAndIpLimitsBeforeDelivery() {
        given(provider.supports(OtpChannel.EMAIL)).willReturn(true);
        given(provider.name()).willReturn("mock");
        given(rateLimiter.tryAcquire(eq("dest:ravi@example.com"), eq(5), any(Duration.class)))
                .willReturn(RateLimiter.Decision.allow());
        given(rateLimiter.tryAcquire(eq("ip:127.0.0.1"), eq(20), any(Duration.class)))
                .willReturn(RateLimiter.Decision.allow());
        given(breaker.tryPass()).willReturn(true);

        String result = service().send(OtpChannel.EMAIL, " Ravi@Example.com ", "123456", " 127.0.0.1 ");

        assertEquals("mock", result);
        org.mockito.Mockito.verify(provider).send(OtpChannel.EMAIL, "ravi@example.com", "123456");
        org.mockito.Mockito.verify(breaker).onSuccess();
    }

    /**
     * Covers validation failure for a malformed SMS destination.
     *
     * <p>Act: submit a five-digit number to an SMS delivery request. Assert: the service returns
     * the validation error code and none of the downstream collaborators are touched. This
     * proves input checks happen before quota consumption or provider work.
     */
    @Test
    void invalidDestinationNeverConsumesRateLimitOrCallsProvider() {
        InvalidRequestException error = assertThrows(InvalidRequestException.class,
                () -> service().send(OtpChannel.SMS, "12345", "123456", "127.0.0.1"));

        assertEquals("VALIDATION", error.getCode());
        org.mockito.Mockito.verifyNoInteractions(provider, rateLimiter, breaker);
    }

    /**
     * Covers a destination quota denial.
     *
     * <p>Arrange: the SMS provider is valid but the destination limiter denies the request with
     * a 40-second retry delay. Act: send a valid SMS destination. Assert: the exception retains
     * that delay and the breaker/provider are not called, because rate-limited requests must stop
     * before delivery processing begins.
     */
    @Test
    void rejectedRateLimitStopsBeforeCircuitBreakerAndProvider() {
        given(provider.supports(OtpChannel.SMS)).willReturn(true);
        given(rateLimiter.tryAcquire(eq("dest:9822000000"), eq(5), any(Duration.class)))
                .willReturn(new RateLimiter.Decision(false, 40));

        RateLimitedException error = assertThrows(RateLimitedException.class,
                () -> service().send(OtpChannel.SMS, "9822000000", "123456", null));

        assertEquals(40, error.getRetryAfterSeconds());
        org.mockito.Mockito.verify(breaker, org.mockito.Mockito.never()).tryPass();
        org.mockito.Mockito.verify(provider, org.mockito.Mockito.never()).send(any(), any(), any());
    }

    /**
     * Covers recovery after one transient provider failure.
     *
     * <p>Arrange: allow the request and configure the provider to throw a retryable exception on
     * its first call, then succeed on the next. Act: send the SMS OTP. Assert: the service returns
     * the provider name, the provider is called exactly twice, breaker success is reported, and
     * breaker failure is not reported. This demonstrates that a successful retry counts as an
     * overall successful delivery.
     */
    @Test
    void retriesRetryableProviderFailureAndResetsBreakerAfterSuccess() {
        given(provider.supports(OtpChannel.SMS)).willReturn(true);
        given(provider.name()).willReturn("mock");
        given(rateLimiter.tryAcquire(any(), eq(5), any(Duration.class)))
                .willReturn(RateLimiter.Decision.allow());
        given(breaker.tryPass()).willReturn(true);
        org.mockito.Mockito.doThrow(new OtpDeliveryException("temporary", true))
                .doNothing().when(provider).send(OtpChannel.SMS, "9822000000", "123456");

        assertEquals("mock", service().send(OtpChannel.SMS, "9822000000", "123456", null));

        org.mockito.Mockito.verify(provider, org.mockito.Mockito.times(2))
                .send(OtpChannel.SMS, "9822000000", "123456");
        org.mockito.Mockito.verify(breaker).onSuccess();
        org.mockito.Mockito.verify(breaker, org.mockito.Mockito.never()).onFailure();
    }

    /**
     * Covers exhaustion of the configured retry attempts.
     *
     * <p>Arrange: allow quota and breaker admission, then make every provider call fail with a
     * retryable offline error. Act: attempt delivery. Assert: after the configured attempts the
     * service raises HTTP 503 with code {@code PROVIDER_DOWN} and reports breaker failure.
     */
    @Test
    void opensBreakerAfterFinalRetryableFailure() {
        given(provider.supports(OtpChannel.SMS)).willReturn(true);
        given(provider.name()).willReturn("mock");
        given(rateLimiter.tryAcquire(any(), eq(5), any(Duration.class)))
                .willReturn(RateLimiter.Decision.allow());
        given(breaker.tryPass()).willReturn(true);
        org.mockito.Mockito.doThrow(new OtpDeliveryException("offline", true))
                .when(provider).send(OtpChannel.SMS, "9822000000", "123456");

        DeliveryUnavailableException error = assertThrows(DeliveryUnavailableException.class,
                () -> service().send(OtpChannel.SMS, "9822000000", "123456", null));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatus());
        assertEquals("PROVIDER_DOWN", error.getCode());
        org.mockito.Mockito.verify(breaker).onFailure();
    }

    /**
     * Constructs the service with test-sized quotas and deterministic retry timing.
     *
     * <p>The values match the expectations in the stubs: five requests per destination, twenty
     * per IP, two total provider attempts, and no sleep between attempts.
     */
    private OtpDeliveryService service() {
        return new OtpDeliveryService(provider, rateLimiter, breaker, 5, 20, 2, 0);
    }

}
