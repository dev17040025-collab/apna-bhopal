package com.apnabhopal.dto;

/**
 * Send OTP: give EITHER email (free email OTP) OR mobile.
 * role: CLIENT (customer) / OWNER / ADMIN = which login page. Empty = CLIENT.
 */
public record SendOtpRequest(String mobile, String email, String role) {}
