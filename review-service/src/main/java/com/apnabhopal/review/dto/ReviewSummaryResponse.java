package com.apnabhopal.review.dto;

import java.util.List;

public record ReviewSummaryResponse(double average, long count, List<ReviewResponse> reviews) {
}
