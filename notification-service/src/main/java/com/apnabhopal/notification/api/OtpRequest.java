package com.apnabhopal.notification.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body of POST /internal/otp.
 * channel: EMAIL or SMS. destination: email address or 10 digit mobile. clientIp: end user's IP (rate limit).
 */
public record OtpRequest(
        @NotBlank(message = "channel zaroori hai")
        @Pattern(regexp = "EMAIL|SMS", message = "channel EMAIL ya SMS hona chahiye")
        String channel,

        @NotBlank(message = "destination zaroori hai")
        @Size(max = 120, message = "destination bahut lamba hai")
        String destination,

        @NotBlank(message = "otp zaroori hai")
        @Pattern(regexp = "^\\d{4,8}$", message = "otp 4 se 8 digit ka hona chahiye")
        String otp,

        @Size(max = 64, message = "clientIp bahut lamba hai")
        String clientIp) {
}
