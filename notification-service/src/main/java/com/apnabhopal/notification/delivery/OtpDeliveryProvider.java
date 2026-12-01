package com.apnabhopal.notification.delivery;

/**
 * One way of delivering an OTP (email, SMS gateway, console).
 * Implementations must never log the OTP, except the dev console provider.
 */
public interface OtpDeliveryProvider {

    String name();

    boolean supports(OtpChannel channel);

    /** destination = email address (EMAIL) or 10 digit mobile (SMS). Throws OtpDeliveryException on failure. */
    void send(OtpChannel channel, String destination, String otp);
}
