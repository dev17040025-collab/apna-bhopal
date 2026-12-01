package com.apnabhopal.review.service;

import com.apnabhopal.review.client.BusinessClient;
import com.apnabhopal.review.dto.BusinessInfo;
import com.apnabhopal.review.dto.MyReviewResponse;
import com.apnabhopal.review.dto.ReviewRequest;
import com.apnabhopal.review.dto.ReviewResponse;
import com.apnabhopal.review.dto.ReviewStatusResponse;
import com.apnabhopal.review.dto.ReviewSummaryResponse;
import com.apnabhopal.review.entity.Review;
import com.apnabhopal.review.exception.ApiException;
import com.apnabhopal.review.repository.ReviewRepository;
import com.apnabhopal.review.security.AuthUser;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BusinessClient businessClient;

    public ReviewService(ReviewRepository reviewRepository, BusinessClient businessClient) {
        this.reviewRepository = reviewRepository;
        this.businessClient = businessClient;
    }

    /** "Enroll": one user = one review per business. Sending again updates the old review. */
    @Transactional
    public ReviewResponse addOrUpdate(AuthUser user, String citySlug, String slug, ReviewRequest req) {
        if (req == null || req.rating() < 1 || req.rating() > 5) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Rating 1 se 5 ke beech honi chahiye");
        }
        String comment = req.comment() == null ? null : req.comment().trim();
        if (comment != null && comment.length() > 500) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Comment 500 akshar se chhota rakho");
        }
        if (comment != null && comment.isEmpty()) {
            comment = null;
        }

        BusinessInfo b = businessClient.findLive(citySlug, slug); // service-to-service call
        if (b.ownerId() != null && b.ownerId().equals(user.id())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Apni khud ki shop ka review nahi de sakte");
        }

        Review r = reviewRepository.findByBusinessIdAndUserId(b.id(), user.id()).orElseGet(Review::new);
        r.setBusinessId(b.id());
        r.setBusinessName(b.name());
        r.setBusinessSlug(slug);
        r.setCitySlug(citySlug);
        r.setUserId(user.id());
        r.setUserName(user.name());
        r.setRating(req.rating());
        r.setComment(comment);
        return toDto(reviewRepository.save(r));
    }

    /** All reviews of one business + average rating. */
    @Transactional(readOnly = true)
    public ReviewSummaryResponse list(String citySlug, String slug) {
        BusinessInfo b = businessClient.findLive(citySlug, slug);
        List<Review> list = reviewRepository.findByBusinessIdOrderByCreatedAtDesc(b.id());
        double avg = list.stream().mapToInt(Review::getRating).average().orElse(0);
        avg = Math.round(avg * 10) / 10.0;
        return new ReviewSummaryResponse(avg, list.size(), list.stream().map(this::toDto).toList());
    }

    /** "Get enrollments by student": every review this user has written. */
    @Transactional(readOnly = true)
    public List<MyReviewResponse> myReviews(AuthUser user) {
        return reviewRepository.findByUserIdOrderByCreatedAtDesc(user.id()).stream()
                .map(r -> new MyReviewResponse(r.getId(), r.getBusinessId(), r.getBusinessName(), r.getCitySlug(),
                        r.getBusinessSlug(), r.getRating(), r.getComment(), r.getCreatedAt()))
                .toList();
    }

    /** "Is the student already enrolled?": has this user already reviewed this business? */
    @Transactional(readOnly = true)
    public ReviewStatusResponse status(AuthUser user, String citySlug, String slug) {
        BusinessInfo b = businessClient.findLive(citySlug, slug);
        return reviewRepository.findByBusinessIdAndUserId(b.id(), user.id())
                .map(r -> new ReviewStatusResponse(true, toDto(r)))
                .orElse(new ReviewStatusResponse(false, null));
    }

    /** Called by the business service when a listing is deleted. */
    @Transactional
    public long deleteForBusiness(Long businessId) {
        return reviewRepository.deleteByBusinessId(businessId);
    }

    private ReviewResponse toDto(Review r) {
        String name = r.getUserName();
        if (name == null || name.isBlank()) {
            name = "Customer";
        }
        return new ReviewResponse(r.getId(), name, r.getRating(), r.getComment(), r.getCreatedAt());
    }
}
