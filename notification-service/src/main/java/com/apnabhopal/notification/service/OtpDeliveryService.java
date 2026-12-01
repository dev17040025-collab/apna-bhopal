package com.apnabhopal.notification.service;

import com.apnabhopal.notification.delivery.OtpChannel;
import com.apnabhopal.notification.delivery.OtpDeliveryException;
import com.apnabhopal.notification.delivery.OtpDeliveryProvider;
import com.apnabhopal.notification.ratelimit.RateLimiter;
import com.apnabhopal.notification.resilience.CircuitBreaker;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Validate -> rate limit (destination + IP) -> circuit breaker -> provider call with retry + exponential backoff. */
@Service
public class OtpDeliveryService {

    private static final Logger log = LoggerFactory.getLogger(OtpDeliveryService.class);
    private static final Duration HOUR = Duration.ofHours(1);
    private static final Pattern MOBILE = Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");

    private final OtpDeliveryProvider provider;
    private final RateLimiter rateLimiter;
    private final CircuitBreaker breaker;
    private final int perDestinationPerHour;
    private final int perIpPerHour;
    private final int maxAttempts;
    private final long initialBackoffMs;

    public OtpDeliveryService(OtpDeliveryProvider provider, RateLimiter rateLimiter, CircuitBreaker breaker,
                              @Value("${app.ratelimit.per-destination-per-hour:5}") int perDestinationPerHour,
                              @Value("${app.ratelimit.per-ip-per-hour:20}") int perIpPerHour,
                              @Value("${app.retry.max-attempts:3}") int maxAttempts,
                              @Value("${app.retry.initial-backoff-ms:500}") long initialBackoffMs) {
        this.provider = provider;
        this.rateLimiter = rateLimiter;
        this.breaker = breaker;
        this.perDestinationPerHour = perDestinationPerHour;
        this.perIpPerHour = perIpPerHour;
        this.maxAttempts = Math.max(1, maxAttempts);
        this.initialBackoffMs = Math.max(0, initialBackoffMs);
    }

    /** Returns the provider name on success. */
    public String send(OtpChannel channel, String destinationIn, String otp, String clientIp) {
        String destination = normalize(channel, destinationIn);
        if (!provider.supports(channel)) {
            throw new InvalidRequestException("CHANNEL_NOT_SUPPORTED",
                    "Is server par " + channel + " OTP chalu nahi hai (provider: " + provider.name() + ")");
        }

        RateLimiter.Decision byDest = rateLimiter.tryAcquire("dest:" + destination, perDestinationPerHour, HOUR);
        if (!byDest.allowed()) {
            throw new RateLimitedException("1 ghante mein " + perDestinationPerHour
                    + " se zyada OTP nahi bhej sakte. Thodi der baad try karein.", byDest.retryAfterSeconds());
        }
        if (clientIp != null && !clientIp.isBlank()) {
            RateLimiter.Decision byIp = rateLimiter.tryAcquire("ip:" + clientIp.trim(), perIpPerHour, HOUR);
            if (!byIp.allowed()) {
                throw new RateLimitedException("Bahut zyada OTP requests. Thodi der baad try karein.", byIp.retryAfterSeconds());
            }
        }

        if (!breaker.tryPass()) {
            throw new DeliveryUnavailableException(HttpStatus.SERVICE_UNAVAILABLE, "CIRCUIT_OPEN",
                    "OTP service abhi band hai, " + breaker.secondsUntilRetry() + " second baad try karein");
        }

        long backoff = initialBackoffMs;
        for (int attempt = 1; ; attempt++) {
            try {
                provider.send(channel, destination, otp);
                breaker.onSuccess();
                log.info("OTP sent via {} ({}) to {}", provider.name(), channel, mask(channel, destination));
                return provider.name();
            } catch (OtpDeliveryException e) {
                boolean lastTry = !e.isRetryable() || attempt >= maxAttempts;
                log.warn("OTP attempt {}/{} failed via {}: {}", attempt, maxAttempts, provider.name(), e.getMessage());
                if (lastTry) {
                    breaker.onFailure();
                    if (e.isRetryable()) {
                        throw new DeliveryUnavailableException(HttpStatus.SERVICE_UNAVAILABLE, "PROVIDER_DOWN",
                                "OTP provider abhi jawab nahi de raha, thodi der baad try karein");
                    }
                    throw new DeliveryUnavailableException(HttpStatus.BAD_GATEWAY, "PROVIDER_REJECTED",
                            "OTP provider ne request reject ki, admin config check kare");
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
        m.put("email", provider.supports(OtpChannel.EMAIL));
        m.put("sms", provider.supports(OtpChannel.SMS));
        m.put("circuit", breaker.state().name());
        return m;
    }

    private static String normalize(OtpChannel channel, String destination) {
        String d = destination == null ? "" : destination.trim();
        if (channel == OtpChannel.EMAIL) {
            d = d.toLowerCase(Locale.ROOT);
            if (!EMAIL.matcher(d).matches()) {
                throw new InvalidRequestException("VALIDATION", "Sahi email address bhejein");
            }
        } else if (!MOBILE.matcher(d).matches()) {
            throw new InvalidRequestException("VALIDATION", "mobile 10 digit ka Indian number hona chahiye");
        }
        return d;
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Never log full email/mobile: ra***@gmail.com, 98XXXXXX10 */
    static String mask(OtpChannel channel, String d) {
        if (channel == OtpChannel.EMAIL) {
            int at = d.indexOf('@');
            return at <= 2 ? "***" + d.substring(Math.max(at, 0)) : d.substring(0, 2) + "***" + d.substring(at);
        }
        return d.length() == 10 ? d.substring(0, 2) + "XXXXXX" + d.substring(8) : "XXXXXXXXXX";
    }
}
