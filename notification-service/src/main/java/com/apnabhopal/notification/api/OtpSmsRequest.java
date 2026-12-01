package com.apnabhopal.notification.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Body of POST /internal/sms/otp. clientIp is the end user's IP (used for per-IP rate limiting). */
public record OtpSmsRequest(
        @NotBlank(message = "mobile zaroori hai")
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "mobile 10 digit ka Indian number hona chahiye")
        String mobile,

        @NotBlank(message = "otp zaroori hai")
        @Pattern(regexp = "^\\d{4,8}$", message = "otp 4 se 8 digit ka hona chahiye")
        String otp,

        @Size(max = 64, message = "clientIp bahut lamba hai")
        String clientIp) {
}
