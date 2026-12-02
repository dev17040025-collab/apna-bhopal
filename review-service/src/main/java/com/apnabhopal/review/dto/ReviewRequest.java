package com.apnabhopal.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @Min(value = 1, message = "Rating 1 se 5 ke beech honi chahiye")
        @Max(value = 5, message = "Rating 1 se 5 ke beech honi chahiye")
        int rating,

        @Size(max = 500, message = "Comment 500 akshar se chhota rakhein")
        String comment) {
}
