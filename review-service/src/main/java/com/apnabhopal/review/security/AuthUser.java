package com.apnabhopal.review.security;

/** Logged-in user taken from the JWT (the token is issued by the business service). */
public record AuthUser(Long id, String name, String role) {
}
