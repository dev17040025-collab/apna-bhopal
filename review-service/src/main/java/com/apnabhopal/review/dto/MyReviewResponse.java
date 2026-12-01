package com.apnabhopal.review.dto;

import java.time.LocalDateTime;

/** One row of "My Reviews" (like "get enrollments by student"). */
public record MyReviewResponse(Long id, Long businessId, String businessName, String citySlug, String businessSlug,
                               int rating, String comment, LocalDateTime createdAt) {
}
