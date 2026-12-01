package com.apnabhopal.notification.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Picks exactly one provider from app.sms.provider. Wrong config = app does not start (fail fast). */
@Configuration
public class SmsProviderConfig {

    private static final Logger log = LoggerFactory.getLogger(SmsProviderConfig.class);

    @Bean
    SmsProvider smsProvider(@Value("${app.sms.provider:console}") String provider,
                            @Value("${app.sms.fast2sms.api-key:}") String fast2smsKey,
                            @Value("${app.sms.msg91.auth-key:}") String msg91Key,
                            @Value("${app.sms.msg91.template-id:}") String msg91Template,
                            @Value("${app.sms.connect-timeout-ms:3000}") long connectMs,
                            @Value("${app.sms.request-timeout-ms:5000}") long requestMs) {
        SmsProvider p = switch (provider.trim().toLowerCase()) {
            case "console" -> new ConsoleSmsProvider();
            case "fast2sms" -> new Fast2SmsProvider(fast2smsKey, connectMs, requestMs);
            case "msg91" -> new Msg91SmsProvider(msg91Key, msg91Template, connectMs, requestMs);
            default -> throw new IllegalStateException(
                    "app.sms.provider galat hai: '" + provider + "' (console | fast2sms | msg91)");
        };
        log.info("SMS provider active: {}", p.name());
        if ("console".equals(p.name())) {
            log.warn("Console provider: OTP sirf console mein dikhega, asli SMS nahi jayega (sirf dev ke liye)");
        }
        return p;
    }
}
