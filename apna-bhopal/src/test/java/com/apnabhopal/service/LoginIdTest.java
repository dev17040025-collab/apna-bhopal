package com.apnabhopal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.apnabhopal.entity.OtpChannel;
import com.apnabhopal.exception.ApiException;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the value object used to identify an OTP recipient.
 *
 * <p>{@code LoginId} is a pure value type with no repository, network, or Spring dependencies,
 * so plain JUnit assertions are sufficient. These tests document the canonical channel/value
 * pair produced for email and mobile input and the validation errors for unusable input.
 */
class LoginIdTest {

    /**
     * Covers canonicalization of an email login identifier.
     *
     * <p>Arrange/Act: pass an email containing leading/trailing whitespace and mixed case while
     * leaving the mobile field empty. Assert: the channel is EMAIL, the stored value is trimmed
     * and lowercase, and the convenience predicate identifies it as an email.
     */
    @Test
    void emailIsTrimmedAndNormalizedToLowercase() {
        LoginId loginId = LoginId.of(null, "  Ravi@Example.COM  ");

        assertEquals(OtpChannel.EMAIL, loginId.channel());
        assertEquals("ravi@example.com", loginId.value());
        assertTrue(loginId.isEmail());
    }

    /**
     * Documents which identifier wins when both optional login fields are populated.
     *
     * <p>Act: provide both a mobile number and an email. Assert: the returned value object uses
     * the email channel and normalized email value. Explicit precedence prevents callers from
     * interpreting one request as two possible accounts.
     */
    @Test
    void emailTakesPrecedenceWhenBothEmailAndMobileAreProvided() {
        LoginId loginId = LoginId.of("9822000000", "ravi@example.com");

        assertEquals(new LoginId(OtpChannel.EMAIL, "ravi@example.com"), loginId);
    }

    /**
     * Covers normalization and validation for the SMS login channel.
     *
     * <p>A whitespace-padded ten-digit number is accepted and represented as an SMS destination.
     * A too-short number is rejected with {@link ApiException}; checking both examples documents
     * the boundary between canonical valid input and client validation failure.
     */
    @Test
    void mobileAcceptsOnlyAValidIndianTenDigitNumber() {
        LoginId loginId = LoginId.of("  9822000000  ", null);

        assertEquals(new LoginId(OtpChannel.SMS, "9822000000"), loginId);
        assertThrows(ApiException.class, () -> LoginId.of("12345", null));
    }

    /**
     * Covers a request that contains no usable email or mobile identifier.
     *
     * <p>Act: pass a blank mobile and no email. Assert: construction fails with the service's
     * validation message. This is a malformed-request case, distinct from a well-formed identifier
     * that simply has no matching user.
     */
    @Test
    void rejectsRequestWithoutAnyLoginIdentifier() {
        ApiException error = assertThrows(ApiException.class, () -> LoginId.of(" ", null));

        assertEquals("Email ya 10 digit mobile number likhein", error.getMessage());
    }
}
