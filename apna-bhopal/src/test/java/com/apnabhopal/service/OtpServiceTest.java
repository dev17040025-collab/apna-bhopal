package com.apnabhopal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.apnabhopal.client.NotificationClient;
import com.apnabhopal.entity.OtpChannel;
import com.apnabhopal.entity.OtpToken;
import com.apnabhopal.exception.ApiException;
import com.apnabhopal.repository.OtpTokenRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Unit tests for OTP creation, resend throttling, and verification state changes.
 *
 * <p>Mockito replaces persistence, password hashing, and notification delivery. This makes the
 * tests able to inspect the token passed to storage and prove that external delivery happens
 * only on the allowed path. Mutable service configuration is set to explicit test values before
 * every case so cooldown and expiry behavior does not depend on application properties.
 */
@ExtendWith(MockitoExtension.class)
class OtpServiceTest {

    /** Mocked token store; tests inspect save calls and provide the active/recent token state. */
    @Mock
    private OtpTokenRepository otpTokenRepository;

    /** Mocked password encoder so tests can assert hashing and matching without real cryptography. */
    @Mock
    private PasswordEncoder passwordEncoder;

    /** Mocked delivery boundary used to verify OTP dispatch and suppression. */
    @Mock
    private NotificationClient notificationClient;

    /** Service under test with all three collaborators injected. */
    @InjectMocks
    private OtpService service;

    /**
     * Establishes deterministic OTP policy before each test.
     *
     * <p>ReflectionTestUtils sets the service's configuration fields directly: five-minute
     * expiry, three allowed attempts, a 60-second resend window, and production-style behavior
     * with dev mode disabled. Resetting these values for each test prevents policy state from
     * leaking between scenarios.
     */
    @BeforeEach
    void configureOtpRules() {
        ReflectionTestUtils.setField(service, "expiryMinutes", 5);
        ReflectionTestUtils.setField(service, "maxAttempts", 3);
        ReflectionTestUtils.setField(service, "resendSeconds", 60);
        ReflectionTestUtils.setField(service, "devMode", false);
    }

    /**
     * Covers the normal OTP-send path and protects the stored-secret boundary.
     *
     * <p>Arrange: report no recent token, make the encoder return a known hash, let save return
     * its input, and enable the notification client. Act: request an email OTP. Assert: capture
     * the saved token and verify it contains the hash and destination, then verify the delivery
     * client receives the channel, destination, a generated code, and client IP. The test
     * deliberately checks the persisted hash rather than expecting plaintext storage.
     */
    @Test
    void sendPersistsOnlyTheEncodedOtpBeforeDispatch() {
        LoginId id = new LoginId(OtpChannel.EMAIL, "ravi@example.com");
        given(otpTokenRepository.findTopByDestinationOrderByCreatedAtDesc(id.value()))
                .willReturn(Optional.empty());
        given(passwordEncoder.encode(any())).willReturn("bcrypt-hash");
        given(otpTokenRepository.save(any(OtpToken.class))).willAnswer(invocation -> invocation.getArgument(0));
        given(notificationClient.isEnabled()).willReturn(true);

        service.send(id, "127.0.0.1");

        org.mockito.ArgumentCaptor<OtpToken> token = org.mockito.ArgumentCaptor.forClass(OtpToken.class);
        verify(otpTokenRepository).save(token.capture());
        assertEquals("bcrypt-hash", token.getValue().getOtpHash());
        assertEquals(id.value(), token.getValue().getDestination());
        verify(notificationClient).sendOtp(
                org.mockito.ArgumentMatchers.eq(OtpChannel.EMAIL),
                org.mockito.ArgumentMatchers.eq(id.value()),
                any(String.class),
                org.mockito.ArgumentMatchers.eq("127.0.0.1"));
    }

    /**
     * Covers resend throttling while the previous OTP is still inside the cooldown.
     *
     * <p>Arrange: return a token created ten seconds ago, which is newer than the configured
     * 60-second resend interval. Act: request another OTP for the same destination. Assert:
     * the service returns HTTP 429 and neither saves another token nor calls the notification
     * client. The negative verifications protect both persistence and delivery side effects.
     */
    @Test
    void resendInsideCooldownIsRejectedBeforeGeneratingOrSendingAnotherCode() {
        OtpToken recent = OtpToken.builder().createdAt(LocalDateTime.now().minusSeconds(10)).build();
        given(otpTokenRepository.findTopByDestinationOrderByCreatedAtDesc("ravi@example.com"))
                .willReturn(Optional.of(recent));

        ApiException error = assertThrows(ApiException.class,
                () -> service.send(new LoginId(OtpChannel.EMAIL, "ravi@example.com"), null));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, error.getStatus());
        verify(otpTokenRepository, never()).save(any(OtpToken.class));
        verify(notificationClient, never()).sendOtp(any(), any(), any(), any());
    }

    /**
     * Covers state tracking when a submitted OTP does not match the stored hash.
     *
     * <p>Arrange: provide an unexpired, unused token with one previous attempt and make the
     * encoder comparison fail. Act: verify a wrong code. Assert: the service reports the
     * invalid-code message, increments attempts to two, and saves the mutated token. Persisting
     * the count is essential so repeated guesses cannot bypass the configured limit.
     */
    @Test
    void wrongOtpSavesAttemptCountBeforeReturningError() {
        OtpToken token = OtpToken.builder().destination("ravi@example.com").otpHash("hash")
                .expiresAt(LocalDateTime.now().plusMinutes(5)).attempts(1).build();
        given(otpTokenRepository.findTopByDestinationAndUsedFalseOrderByCreatedAtDesc("ravi@example.com"))
                .willReturn(Optional.of(token));
        given(passwordEncoder.matches("000000", "hash")).willReturn(false);

        ApiException error = assertThrows(ApiException.class, () -> service.verify(
                new LoginId(OtpChannel.EMAIL, "ravi@example.com"), "000000"));

        assertEquals("Galat OTP", error.getMessage());
        assertEquals(2, token.getAttempts());
        verify(otpTokenRepository).save(token);
    }

    /**
     * Covers successful verification of an unexpired token.
     *
     * <p>Arrange: provide an unused token and configure the encoder comparison to match the
     * submitted code. Act: verify it. Assert: the token becomes used, its attempt count reflects
     * the successful check, and the repository saves the state transition so the code cannot be
     * reused.
     */
    @Test
    void successfulVerificationMarksTokenAsUsed() {
        OtpToken token = OtpToken.builder().destination("ravi@example.com").otpHash("hash")
                .expiresAt(LocalDateTime.now().plusMinutes(5)).build();
        given(otpTokenRepository.findTopByDestinationAndUsedFalseOrderByCreatedAtDesc("ravi@example.com"))
                .willReturn(Optional.of(token));
        given(passwordEncoder.matches("123456", "hash")).willReturn(true);

        service.verify(new LoginId(OtpChannel.EMAIL, "ravi@example.com"), "123456");

        org.junit.jupiter.api.Assertions.assertTrue(token.isUsed());
        assertEquals(1, token.getAttempts());
        verify(otpTokenRepository).save(token);
    }
}
