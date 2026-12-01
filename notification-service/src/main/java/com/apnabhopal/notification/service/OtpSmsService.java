package com.apnabhopal.notification.service;

import com.apnabhopal.notification.ratelimit.RateLimiter;
import com.apnabhopal.notification.resilience.CircuitBreaker;
import com.apnabhopal.notification.sms.SmsProvider;
import com.apnabhopal.notification.sms.SmsProviderException;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Rate limit -> circuit breaker -> provider call with retry + exponential backoff. */
@Service
public class OtpSmsService {

    private static final Logger log = LoggerFactory.getLogger(OtpSmsService.class);
    private static final Duration HOUR = Duration.ofHours(1);

    private final SmsProvider provider;
    private final RateLimiter rateLimiter;
    private final CircuitBreaker breaker;
    private final int perMobilePerHour;
    private final int perIpPerHour;
    private final int maxAttempts;
    private final long initialBackoffMs;

    public OtpSmsService(SmsProvider provider, RateLimiter rateLimiter, CircuitBreaker breaker,
                         @Value("${app.ratelimit.per-mobile-per-hour:5}") int perMobilePerHour,
                         @Value("${app.ratelimit.per-ip-per-hour:20}") int perIpPerHour,
                         @Value("${app.retry.max-attempts:3}") int maxAttempts,
                         @Value("${app.retry.initial-backoff-ms:500}") long initialBackoffMs) {
        this.provider = provider;
        this.rateLimiter = rateLimiter;
        this.breaker = breaker;
        this.perMobilePerHour = perMobilePerHour;
        this.perIpPerHour = perIpPerHour;
        this.maxAttempts = Math.max(1, maxAttempts);
        this.initialBackoffMs = Math.max(0, initialBackoffMs);
    }

    /** Returns the provider name on success. */
    public String sendOtp(String mobile, String otp, String clientIp) {
        RateLimiter.Decision byMobile = rateLimiter.tryAcquire("mobile:" + mobile, perMobilePerHour, HOUR);
        if (!byMobile.allowed()) {
            throw new RateLimitedException("Is number par 1 ghante mein " + perMobilePerHour
                    + " se zyada OTP nahi bhej sakte. Thodi der baad try karein.", byMobile.retryAfterSeconds());
        }
        if (clientIp != null && !clientIp.isBlank()) {
            RateLimiter.Decision byIp = rateLimiter.tryAcquire("ip:" + clientIp.trim(), perIpPerHour, HOUR);
            if (!byIp.allowed()) {
                throw new RateLimitedException("Bahut zyada OTP requests. Thodi der baad try karein.",
                        byIp.retryAfterSeconds());
            }
        }

        if (!breaker.tryPass()) {
            throw new SmsUnavailableException(HttpStatus.SERVICE_UNAVAILABLE, "CIRCUIT_OPEN",
                    "SMS service abhi band hai, " + breaker.secondsUntilRetry() + " second baad try karein");
        }

        long backoff = initialBackoffMs;
        for (int attempt = 1; ; attempt++) {
            try {
                provider.sendOtp(mobile, otp);
                breaker.onSuccess();
                log.info("OTP SMS sent via {} to {}", provider.name(), mask(mobile));
                return provider.name();
            } catch (SmsProviderException e) {
                boolean lastTry = !e.isRetryable() || attempt >= maxAttempts;
                log.warn("SMS attempt {}/{} failed via {}: {}", attempt, maxAttempts, provider.name(), e.getMessage());
                if (lastTry) {
                    breaker.onFailure();
                    if (e.isRetryable()) {
                        throw new SmsUnavailableException(HttpStatus.SERVICE_UNAVAILABLE, "PROVIDER_DOWN",
                                "SMS provider abhi jawab nahi de raha, thodi der baad try karein");
                    }
                    throw new SmsUnavailableException(HttpStatus.BAD_GATEWAY, "PROVIDER_REJECTED",
                            "SMS provider ne request reject ki, admin config check kare");
                }
                sleep(backoff);
                backoff *= 2;
            }
        }
    }

    public Map<String, Object> status() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("service", "notification-service");
        m.put("provider", provider.name());
        m.put("circuit", breaker.state().name());
        return m;
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** 98XXXXXX10: never log full numbers in production logs. */
    static String mask(String mobile) {
        return mobile.length() == 10 ? mobile.substring(0, 2) + "XXXXXX" + mobile.substring(8) : "XXXXXXXXXX";
    }
}
