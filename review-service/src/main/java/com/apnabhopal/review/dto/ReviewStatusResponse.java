package com.apnabhopal.review.dto;

/** "Have I already reviewed this business?" (like "is the student already enrolled?"). */
public record ReviewStatusResponse(boolean reviewed, ReviewResponse review) {
}
