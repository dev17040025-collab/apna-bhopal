package com.apnabhopal.review.repository;

import com.apnabhopal.review.entity.Review;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByBusinessIdOrderByCreatedAtDesc(Long businessId);

    Optional<Review> findByBusinessIdAndUserId(Long businessId, Long userId);

    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);

    long deleteByBusinessId(Long businessId);
}
