package com.apnabhopal.review.controller;

import jakarta.validation.Valid;
import com.apnabhopal.review.dto.MyReviewResponse;
import com.apnabhopal.review.dto.ReviewRequest;
import com.apnabhopal.review.dto.ReviewResponse;
import com.apnabhopal.review.dto.ReviewStatusResponse;
import com.apnabhopal.review.dto.ReviewSummaryResponse;
import com.apnabhopal.review.security.AuthUser;
import com.apnabhopal.review.service.ReviewService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    /** Public: all reviews of a business. */
    @GetMapping("/api/public/{citySlug}/businesses/{slug}/reviews")
    public ReviewSummaryResponse list(@PathVariable String citySlug, @PathVariable String slug) {
        return service.list(citySlug, slug);
    }

    /** Login: write or update my review ("enroll"). */
    @PostMapping("/api/user/{citySlug}/businesses/{slug}/reviews")
    public ReviewResponse add(@AuthenticationPrincipal AuthUser user, @PathVariable String citySlug,
                              @PathVariable String slug, @Valid @RequestBody ReviewRequest req) {
        return service.addOrUpdate(user, citySlug, slug, req);
    }

    /** Login: have I already reviewed this business? ("already enrolled?") */
    @GetMapping("/api/user/{citySlug}/businesses/{slug}/reviews/mine")
    public ReviewStatusResponse mine(@AuthenticationPrincipal AuthUser user, @PathVariable String citySlug,
                                     @PathVariable String slug) {
        return service.status(user, citySlug, slug);
    }

    /** Login: all my reviews ("enrollments by student"). */
    @GetMapping("/api/user/reviews")
    public List<MyReviewResponse> myReviews(@AuthenticationPrincipal AuthUser user) {
        return service.myReviews(user);
    }
}
