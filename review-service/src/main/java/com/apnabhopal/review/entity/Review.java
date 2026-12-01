package com.apnabhopal.review.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Business and user live in the business service's database, so here they are plain IDs (no @ManyToOne).
 * Business name/slug are copied in so "My Reviews" can be shown without extra calls.
 */
@Entity
@Table(name = "review",
        uniqueConstraints = @UniqueConstraint(columnNames = {"business_id", "user_id"}),
        indexes = @Index(name = "idx_review_user", columnList = "user_id"))
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(name = "business_name", length = 120)
    private String businessName;

    @Column(name = "business_slug", length = 140)
    private String businessSlug;

    @Column(name = "city_slug", length = 60)
    private String citySlug;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "user_name", length = 80)
    private String userName;

    @Column(nullable = false)
    private int rating;

    @Column(name = "comment_text", length = 500)
    private String comment;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public Long getBusinessId() { return businessId; }
    public void setBusinessId(Long businessId) { this.businessId = businessId; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public String getBusinessSlug() { return businessSlug; }
    public void setBusinessSlug(String businessSlug) { this.businessSlug = businessSlug; }
    public String getCitySlug() { return citySlug; }
    public void setCitySlug(String citySlug) { this.citySlug = citySlug; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
