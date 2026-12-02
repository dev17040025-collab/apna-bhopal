package com.apnabhopal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Verify OTP: the same email OR mobile that was used for send-otp. */
public record VerifyOtpRequest(
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Sahi 10 digit ka mobile number likhein")
        String mobile,

        @Email(message = "Sahi email address likhein")
        @Size(max = 120, message = "Sahi email address likhein")
        String email,

        @NotBlank(message = "6 digit ka OTP likhein")
        @Pattern(regexp = "^\\d{6}$", message = "6 digit ka OTP likhein")
        String otp,

        @Size(max = 60, message = "Naam 60 akshar se chhota rakhein")
        String name,

        @Pattern(regexp = "(?i)^(CLIENT|OWNER|ADMIN)?$", message = "role CLIENT, OWNER ya ADMIN hona chahiye")
        String role) {}
