package com.apnabhopal.review.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.apnabhopal.review.client.BusinessClient;
import com.apnabhopal.review.dto.BusinessInfo;
import com.apnabhopal.review.dto.ReviewRequest;
import com.apnabhopal.review.entity.Review;
import com.apnabhopal.review.exception.ApiException;
import com.apnabhopal.review.repository.ReviewRepository;
import com.apnabhopal.review.security.AuthUser;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

/**
 * Unit tests for review creation, ownership rules, summary mapping, and user review status.
 *
 * <p>The business-service client and review repository are mocked, so these tests do not issue
 * network calls or require a database. Repository stubs define the scenario; verifications and
 * captured entities then show whether the service made the right decision and persisted the
 * expected state.
 */
@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    /** Persistence boundary used to find existing reviews and inspect newly saved reviews. */
    @Mock
    private ReviewRepository reviewRepository;

    /** Cross-service lookup that confirms a business is live and supplies its owner/business IDs. */
    @Mock
    private BusinessClient businessClient;

    /** Service under test with mocked database and HTTP collaborators injected. */
    @InjectMocks
    private ReviewService service;

    /**
     * Covers a client adding a review to a live business for the first time.
     *
     * <p>Arrange: return live-business metadata, report no prior review for this user, and make
     * save return its input entity. Act: submit a five-star review with a padded comment. Assert:
     * capture the saved entity to check business/user IDs and trimmed comment, then inspect the
     * response's display name and rating. Capturing the entity validates persistence mapping,
     * not just response construction.
     */
    @Test
    void addTrimsCommentAndPersistsOneReviewForTheUser() {
        AuthUser user = new AuthUser(8L, "Ravi", "CLIENT");
        given(businessClient.findLive("bhopal", "chai-point"))
                .willReturn(new BusinessInfo(3L, 99L, "Chai Point", "LIVE"));
        given(reviewRepository.findByBusinessIdAndUserId(3L, 8L)).willReturn(Optional.empty());
        given(reviewRepository.save(any(Review.class))).willAnswer(invocation -> invocation.getArgument(0));

        var response = service.addOrUpdate(user, "bhopal", "chai-point", new ReviewRequest(5, "  Great tea  "));

        ArgumentCaptor<Review> savedReview = ArgumentCaptor.forClass(Review.class);
        verify(reviewRepository).save(savedReview.capture());
        assertEquals(3L, savedReview.getValue().getBusinessId());
        assertEquals(8L, savedReview.getValue().getUserId());
        assertEquals("Great tea", savedReview.getValue().getComment());
        assertEquals("Ravi", response.userName());
        assertEquals(5, response.rating());
    }

    /**
     * Covers the rule preventing a business owner from reviewing their own listing.
     *
     * <p>Arrange: the business lookup identifies user 8 as the owner. Act: submit a review as
     * that same user with the OWNER role. Assert: the service returns HTTP 400 and the repository
     * never saves a review, preventing self-reviews from becoming persistent data.
     */
    @Test
    void rejectsOwnersReviewingTheirOwnBusinessBeforeSaving() {
        given(businessClient.findLive("bhopal", "my-shop"))
                .willReturn(new BusinessInfo(3L, 8L, "My Shop", "LIVE"));

        ApiException error = assertThrows(ApiException.class, () -> service.addOrUpdate(
                new AuthUser(8L, "Owner", "OWNER"), "bhopal", "my-shop", new ReviewRequest(5, "Nice")));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verify(reviewRepository, never()).save(any(Review.class));
    }

    /**
     * Covers validation of the rating range before dependency calls.
     *
     * <p>Act: submit rating zero, below the accepted range. Assert: the service raises HTTP 400
     * and {@link #verifyNoInteractions()} confirms neither the business client nor repository
     * was called. This makes the fail-fast validation order explicit.
     */
    @Test
    void rejectsInvalidRatingBeforeCallingOtherServices() {
        ApiException error = assertThrows(ApiException.class, () -> service.addOrUpdate(
                new AuthUser(8L, "Ravi", "CLIENT"), "bhopal", "shop", new ReviewRequest(0, null)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verifyNoInteractions();
    }

    /**
     * Covers public review-summary aggregation and safe reviewer-name presentation.
     *
     * <p>Arrange: return two reviews rated four and five, one with a blank reviewer name. Act:
     * request the listing's summary. Assert: the average is 4.5, the count is two, the blank
     * name is presented as {@code Customer}, and the nonblank name is preserved in the response.
     */
    @Test
    void blankReviewerNameIsPresentedAsCustomerAndAverageIsRoundedToOneDecimal() {
        given(businessClient.findLive("bhopal", "shop"))
                .willReturn(new BusinessInfo(3L, null, "Shop", "LIVE"));
        Review first = review(3L, 8L, "", 4, "Good");
        Review second = review(3L, 9L, "Asha", 5, "Great");
        given(reviewRepository.findByBusinessIdOrderByCreatedAtDesc(3L)).willReturn(List.of(first, second));

        var summary = service.list("bhopal", "shop");

        assertEquals(4.5, summary.average());
        assertEquals(2, summary.count());
        assertEquals("Customer", summary.reviews().get(0).userName());
        assertEquals("Asha", summary.reviews().get(1).userName());
    }

    /**
     * Covers status lookup for a user who has not reviewed the business.
     *
     * <p>Arrange: return live-business metadata and no review for the user/business pair. Act:
     * request that user's status. Assert: {@code reviewed} is false and the optional review
     * payload is null, allowing clients to distinguish an empty state from an existing review.
     */
    @Test
    void statusDistinguishesReviewedFromNotReviewed() {
        given(businessClient.findLive("bhopal", "shop"))
                .willReturn(new BusinessInfo(3L, null, "Shop", "LIVE"));
        given(reviewRepository.findByBusinessIdAndUserId(3L, 8L)).willReturn(Optional.empty());

        var status = service.status(new AuthUser(8L, "Ravi", "CLIENT"), "bhopal", "shop");

        assertFalse(status.reviewed());
        assertNull(status.review());
    }

    /**
     * Shared assertion used when validation should happen before collaborator access.
     *
     * <p>Verifying both mocks together makes it clear that invalid input does not trigger either
     * a business lookup or a review repository operation.
     */
    private void verifyNoInteractions() {
        org.mockito.Mockito.verifyNoInteractions(businessClient, reviewRepository);
    }

    /**
     * Builds a review fixture for summary tests without involving persistence.
     *
     * <p>Each argument maps directly to a review field that affects ordering, average/count, or
     * the public reviewer response.
     */
    private static Review review(Long businessId, Long userId, String name, int rating, String comment) {
        Review review = new Review();
        review.setBusinessId(businessId);
        review.setUserId(userId);
        review.setUserName(name);
        review.setRating(rating);
        review.setComment(comment);
        return review;
    }
}
