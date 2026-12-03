package com.apnabhopal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.apnabhopal.dto.BannerRequest;
import com.apnabhopal.entity.Banner;
import com.apnabhopal.entity.BannerPlacement;
import com.apnabhopal.exception.ApiException;
import com.apnabhopal.repository.BannerRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

/**
 * Unit tests for banner creation, placement filtering, and response normalization.
 *
 * <p>The repository is mocked so these tests focus on service rules rather than database behavior.
 * Each test arranges the repository response it needs, calls the service, and checks either the
 * returned data, the exception contract, or the repository interaction.
 */
@ExtendWith(MockitoExtension.class)
class BannerServiceTest {

    /** Persistence boundary; stubs and verifications make saves and live-banner queries observable. */
    @Mock
    private BannerRepository bannerRepository;

    /** Service under test with the repository mock injected by Mockito. */
    @InjectMocks
    private BannerService service;

    /**
     * Covers the successful create path and request-to-response normalization.
     *
     * <p>Arrange: make {@code save} return its input entity with a simulated generated ID, as a
     * repository would after persisting it. Act: submit padded title and URL values, a lowercase
     * placement, and a null active flag. Assert: the response contains trimmed values, uppercase
     * placement, and the default active state, and the repository save path was used.
     */
    @Test
    void createTrimsFieldsAndDefaultsActiveToTrue() {
        given(bannerRepository.save(any(Banner.class))).willAnswer(invocation -> {
            Banner saved = invocation.getArgument(0);
            saved.setId(3L);
            return saved;
        });

        var response = service.create(new BannerRequest(
                "  Summer Sale  ", "  /images/sale.png  ", "  /offers  ", "home",
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30), null));

        assertEquals("Summer Sale", response.title());
        assertEquals("/images/sale.png", response.imageUrl());
        assertEquals("/offers", response.linkUrl());
        assertEquals("HOME", response.placement());
        assertTrue(response.active());
        verify(bannerRepository).save(any(Banner.class));
    }

    /**
     * Covers validation of the banner's scheduling window.
     *
     * <p>The end date is deliberately earlier than the start date. The service must reject this
     * impossible schedule with HTTP 400 and a clear message instead of returning a successful
     * banner response.
     */
    @Test
    void rejectsEndDateBeforeStartDate() {
        ApiException error = assertThrows(ApiException.class, () -> service.create(new BannerRequest(
                "Sale", "/sale.png", null, "HOME",
                LocalDate.of(2026, 7, 2), LocalDate.of(2026, 7, 1), true)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        assertEquals("endDate startDate se pehle nahi ho sakti", error.getMessage());
    }

    /**
     * Covers a live-banner query when a caller supplies a placement filter.
     *
     * <p>Arrange: stub the repository's category-placement query. Act: pass a padded, lowercase
     * placement name. Assert: the service parses it into the {@code CATEGORY} enum and invokes
     * the matching repository method with a date argument for live-window filtering.
     */
    @Test
    void liveUsesPlacementFilterOnlyWhenCallerSuppliesOne() {
        given(bannerRepository.findLiveByPlacement(
                org.mockito.ArgumentMatchers.eq(BannerPlacement.CATEGORY),
                org.mockito.ArgumentMatchers.any(LocalDate.class)))
                .willReturn(java.util.List.of());

        service.live(" category ");

        verify(bannerRepository).findLiveByPlacement(
                org.mockito.ArgumentMatchers.eq(BannerPlacement.CATEGORY),
                org.mockito.ArgumentMatchers.any(LocalDate.class));
    }

    /**
     * Covers invalid placement input on the public live-banner query.
     *
     * <p>Act: request a placement that cannot map to the supported enum. Assert: the service
     * reports HTTP 400 instead of silently treating invalid input as a valid empty result.
     */
    @Test
    void rejectsUnknownPlacementInsteadOfReturningAFalseSuccess() {
        ApiException error = assertThrows(ApiException.class, () -> service.live("unknown"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }
}
