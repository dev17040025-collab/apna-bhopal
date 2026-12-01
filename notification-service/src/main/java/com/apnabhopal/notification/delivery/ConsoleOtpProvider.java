package com.apnabhopal.notification.delivery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** DEV ONLY: prints the OTP to the console instead of sending it. Supports email and SMS. */
public class ConsoleOtpProvider implements OtpDeliveryProvider {

    private static final Logger log = LoggerFactory.getLogger(ConsoleOtpProvider.class);

    @Override
    public String name() {
        return "console";
    }

    @Override
    public boolean supports(OtpChannel channel) {
        return true;
    }

    @Override
    public void send(OtpChannel channel, String destination, String otp) {
        log.info("DEV OTP ({}) to {} : {}", channel, destination, otp);
    }
}
