package com.apnabhopal.service;

import com.apnabhopal.client.NotificationClient;
import com.apnabhopal.entity.OtpToken;
import com.apnabhopal.exception.ApiException;
import com.apnabhopal.repository.OtpTokenRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * OTP rules: 6 digits from SecureRandom, stored only as a BCrypt hash, valid for 5 minutes,
 * max 3 verification attempts, 60 second gap before a new OTP (all configurable).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpTokenRepository otpTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationClient notificationClient;
    private final SecureRandom random = new SecureRandom();

    @Value("${app.otp.expiry-minutes:5}")
    private int expiryMinutes;

    @Value("${app.otp.max-attempts:3}")
    private int maxAttempts;

    @Value("${app.otp.resend-seconds:60}")
    private int resendSeconds;

    @Value("${app.otp.dev-mode:false}")
    private boolean devMode;

    /**
     * Creates an OTP and sends it.
     * dev-mode=true: OTP is also printed in this console, and login works even if notification-service is down.
     * dev-mode=false: the OTP must go out through notification-service, otherwise a clear error is returned.
     */
    public void send(LoginId id, String clientIp) {
        otpTokenRepository.findTopByDestinationOrderByCreatedAtDesc(id.value()).ifPresent(last -> {
            if (last.getCreatedAt().isAfter(LocalDateTime.now().minusSeconds(resendSeconds))) {
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                        resendSeconds + " second baad dobara OTP maangein");
            }
        });

        String otp = String.format("%06d", random.nextInt(1_000_000));
        OtpToken saved = otpTokenRepository.save(OtpToken.builder()
                .channel(id.channel())
                .destination(id.value())
                .otpHash(passwordEncoder.encode(otp))
                .expiresAt(LocalDateTime.now().plusMinutes(expiryMinutes))
                .build());

        if (devMode) {
            log.info("DEV OTP for {} = {}", id.value(), otp);
        }

        if (notificationClient.isEnabled()) {
            try {
                notificationClient.sendOtp(id.channel(), id.value(), otp, clientIp);
            } catch (ApiException e) {
                if (devMode) {
                    log.warn("notification-service failed ({}). Dev mode: OTP upar console mein hai.", e.getMessage());
                    return;
                }
                otpTokenRepository.delete(saved); // not delivered: do not block the user for 60 seconds
                throw e;
            }
        } else if (!devMode) {
            otpTokenRepository.delete(saved);
            log.error("OTP not delivered: dev-mode=false and app.notification.enabled=false");
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "OTP service set nahi hai. Admin se sampark karein.");
        }
    }

    // noRollbackFor: the attempt counter must be saved even when the OTP is wrong
    @Transactional(noRollbackFor = ApiException.class)
    public void verify(LoginId id, String otp) {
        if (otp == null || !otp.matches("\\d{6}")) {
            throw bad("6 digit ka OTP likhein");
        }
        OtpToken token = otpTokenRepository.findTopByDestinationAndUsedFalseOrderByCreatedAtDesc(id.value())
                .orElseThrow(() -> bad("Pehle OTP maangein"));
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw bad("OTP expire ho gaya, naya OTP maangein");
        }
        if (token.getAttempts() >= maxAttempts) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Bahut galat koshish, naya OTP maangein");
        }
        token.setAttempts(token.getAttempts() + 1);
        if (!passwordEncoder.matches(otp, token.getOtpHash())) {
            otpTokenRepository.save(token);
            throw bad("Galat OTP");
        }
        token.setUsed(true);
        otpTokenRepository.save(token);
    }

    private ApiException bad(String msg) {
        return new ApiException(HttpStatus.BAD_REQUEST, msg);
    }
}
