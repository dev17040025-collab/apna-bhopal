package com.apnabhopal.review.controller;

import com.apnabhopal.review.client.BusinessClient;
import com.apnabhopal.review.exception.ApiException;
import com.apnabhopal.review.service.ReviewService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** Only for the business service (needs X-Internal-Api-Key): cleans reviews when a listing is deleted. */
@RestController
public class InternalReviewController {

    private final ReviewService service;
    private final byte[] key;

    public InternalReviewController(ReviewService service, @Value("${app.internal-key}") String key) {
        this.service = service;
        this.key = key.getBytes(StandardCharsets.UTF_8);
    }

    @DeleteMapping("/internal/reviews/business/{businessId}")
    public Map<String, Object> deleteForBusiness(
            @RequestHeader(value = BusinessClient.KEY_HEADER, required = false) String given,
            @PathVariable Long businessId) {
        if (given == null || !MessageDigest.isEqual(given.getBytes(StandardCharsets.UTF_8), key)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Internal key galat hai");
        }
        return Map.of("deleted", service.deleteForBusiness(businessId));
    }
}
