package com.apnabhopal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Send OTP: give EITHER email (free email OTP) OR mobile.
 * role: CLIENT (customer) / OWNER / ADMIN = which login page. Empty = CLIENT.
 * "Neither email nor mobile" is checked in LoginId (one of the two is required).
 */
public record SendOtpRequest(
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Sahi 10 digit ka mobile number likhein")
        String mobile,

        @Email(message = "Sahi email address likhein")
        @Size(max = 120, message = "Sahi email address likhein")
        String email,

        @Pattern(regexp = "(?i)^(CLIENT|OWNER|ADMIN)?$", message = "role CLIENT, OWNER ya ADMIN hona chahiye")
        String role) {}
