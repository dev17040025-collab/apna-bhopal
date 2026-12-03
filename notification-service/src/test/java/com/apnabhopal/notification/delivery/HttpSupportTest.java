package com.apnabhopal.notification.delivery;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;

import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for classifying HTTP responses returned by delivery gateways.
 *
 * <p>No HTTP client or network connection is created. A mocked {@link HttpResponse} supplies
 * only the status code, allowing each case to focus on whether the response becomes success or
 * a retryable/non-retryable delivery exception.
 */
class HttpSupportTest {

    /**
     * Covers the retry policy for representative gateway status classes.
     *
     * <p>Arrange responses for rate limiting (429), a server failure (503), and a client error
     * (400). Act: pass each response through the shared status checker. Assert: all three become
     * delivery exceptions, but only the transient rate-limit and server failures are marked
     * retryable; retrying a client error would repeat a request that needs correction.
     */
    @Test
    void retriesRateLimitAndServerErrorsButNotClientErrors() {
        HttpResponse<String> rateLimited = response(429);
        HttpResponse<String> serverError = response(503);
        HttpResponse<String> badRequest = response(400);

        OtpDeliveryException rateLimitError = assertThrows(OtpDeliveryException.class,
                () -> HttpSupport.checkStatus(rateLimited, "gateway"));
        OtpDeliveryException serverErrorResult = assertThrows(OtpDeliveryException.class,
                () -> HttpSupport.checkStatus(serverError, "gateway"));
        OtpDeliveryException requestError = assertThrows(OtpDeliveryException.class,
                () -> HttpSupport.checkStatus(badRequest, "gateway"));

        assertTrue(rateLimitError.isRetryable());
        assertTrue(serverErrorResult.isRetryable());
        assertFalse(requestError.isRetryable());
    }

    /**
     * Covers a successful gateway response.
     *
     * <p>Pass HTTP 200 to the checker and assert implicitly by normal completion: a success
     * status should not be converted into an {@link OtpDeliveryException}.
     */
    @Test
    void successfulStatusDoesNotThrow() {
        HttpSupport.checkStatus(response(200), "gateway");
    }

    /**
     * Creates a minimal response stub for a chosen status code.
     *
     * <p>The status is the only collaborator behavior used by {@code HttpSupport.checkStatus},
     * so other response details are intentionally left unstubbed.
     */
    private static HttpResponse<String> response(int status) {
        HttpResponse<String> response = org.mockito.Mockito.mock(HttpResponse.class);
        given(response.statusCode()).willReturn(status);
        return response;
    }
}
