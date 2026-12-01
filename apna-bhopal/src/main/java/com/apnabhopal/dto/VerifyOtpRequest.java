package com.apnabhopal.dto;

/** Verify OTP: the same email OR mobile that was used for send-otp. */
public record VerifyOtpRequest(String mobile, String email, String otp, String name, String role) {}
