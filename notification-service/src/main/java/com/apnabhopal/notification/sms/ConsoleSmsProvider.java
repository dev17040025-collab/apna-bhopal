package com.apnabhopal.notification.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** DEV ONLY: prints the OTP to the console instead of sending an SMS. */
public class ConsoleSmsProvider implements SmsProvider {

    private static final Logger log = LoggerFactory.getLogger(ConsoleSmsProvider.class);

    @Override
    public String name() {
        return "console";
    }

    @Override
    public void sendOtp(String mobile, String otp) {
        log.info("DEV SMS (console provider) to {} : OTP = {}", mobile, otp);
    }
}
