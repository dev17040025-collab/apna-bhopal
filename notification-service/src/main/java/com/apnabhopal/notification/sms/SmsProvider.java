package com.apnabhopal.notification.sms;

/** One SMS gateway. Implementations must never log the OTP (except the dev console provider). */
public interface SmsProvider {

    String name();

    /** Throws SmsProviderException on failure (retryable or not). */
    void sendOtp(String mobile, String otp);
}
