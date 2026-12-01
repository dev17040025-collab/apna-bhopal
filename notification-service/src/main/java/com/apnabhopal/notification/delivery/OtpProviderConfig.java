package com.apnabhopal.notification.delivery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

/** Picks exactly one provider from OTP_PROVIDER (app.otp.provider). Wrong config = app does not start (fail fast). */
@Configuration
public class OtpProviderConfig {

    private static final Logger log = LoggerFactory.getLogger(OtpProviderConfig.class);

    @Bean
    OtpDeliveryProvider otpDeliveryProvider(@Value("${app.otp.provider:console}") String provider,
                                            ObjectProvider<JavaMailSender> mailSender,
                                            @Value("${app.mail.from:}") String mailFrom,
                                            @Value("${app.mail.from-name:Apna Bhopal}") String mailFromName,
                                            @Value("${app.otp.expiry-minutes:5}") int expiryMinutes,
                                            @Value("${app.sms.fast2sms.api-key:}") String fast2smsKey,
                                            @Value("${app.sms.msg91.auth-key:}") String msg91Key,
                                            @Value("${app.sms.msg91.template-id:}") String msg91Template,
                                            @Value("${app.sms.connect-timeout-ms:3000}") long connectMs,
                                            @Value("${app.sms.request-timeout-ms:5000}") long requestMs) {
        OtpDeliveryProvider p = switch (provider.trim().toLowerCase()) {
            case "console" -> new ConsoleOtpProvider();
            case "email" -> new EmailOtpProvider(mailSender.getIfAvailable(), mailFrom, mailFromName, expiryMinutes);
            case "fast2sms" -> new Fast2SmsProvider(fast2smsKey, connectMs, requestMs);
            case "msg91" -> new Msg91SmsProvider(msg91Key, msg91Template, connectMs, requestMs);
            default -> throw new IllegalStateException(
                    "OTP_PROVIDER galat hai: '" + provider + "' (console | email | fast2sms | msg91)");
        };
        log.info("OTP provider active: {}", p.name());
        if ("console".equals(p.name())) {
            log.warn("Console provider: OTP sirf console mein dikhega (sirf development ke liye)");
        }
        return p;
    }
}
