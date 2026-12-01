package com.apnabhopal.review.dto;

/** Answer from the business service: GET /api/internal/businesses/{city}/{slug}. */
public record BusinessInfo(Long id, Long ownerId, String name, String status) {
}
