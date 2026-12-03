package com.apnabhopal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.apnabhopal.dto.BusinessResponse;
import com.apnabhopal.entity.Business;
import com.apnabhopal.repository.BusinessRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

/**
 * Unit tests for the public business-search boundary.
 *
 * <p>The repository and response-mapping service are mocked so the tests can focus on how query
 * parameters are normalized and converted into a {@link PageRequest}. A captured pageable
 * verifies the exact values sent to persistence rather than inferring them only from the result.
 */
@ExtendWith(MockitoExtension.class)
class PublicBusinessServiceTest {

    /** Search boundary whose arguments are captured to verify sanitization and pagination. */
    @Mock
    private BusinessRepository businessRepository;

    /** Keeps entity-to-response mapping isolated from this search-parameter test. */
    @Mock
    private BusinessService businessService;

    /** Service under test with repository and mapper collaborators injected. */
    @InjectMocks
    private PublicBusinessService service;

    /**
     * Covers normalization of filters and clamping of an oversized search request.
     *
     * <p>Arrange: have the repository return one result in a 50-item page, with a total of 61
     * matches, and map that entity to a response DTO. Act: search with padded category/query
     * values, a negative page, and a requested size of 500. Assert: the returned page reports
     * the expected item count, capped size, and page count; an {@link ArgumentCaptor} also proves
     * the repository received trimmed/lowercase filters and a page request of page 0, size 50.
     */
    @Test
    void trimsSearchValuesAndClampsPageSizeToFifty() {
        Business business = new Business();
        BusinessResponse response = new BusinessResponse(1L, "Shop", "shop", null, null, null, null, null,
                "Bhopal", 2L, "Arera", null, null, "Food", "LIVE", null, false, false, List.of(), null);
        given(businessRepository.searchLive(any(), any(), any(), anyLong(), any(), any(), any()))
                .willReturn(new PageImpl<>(List.of(business), PageRequest.of(0, 50), 61));
        given(businessService.toResponse(business)).willReturn(response);

        var page = service.search("bhopal", " food ", null, " chai ", -4, 500);

        assertEquals(1, page.items().size());
        assertEquals(50, page.size());
        assertEquals(2, page.totalPages());
        ArgumentCaptor<PageRequest> pageable = ArgumentCaptor.forClass(PageRequest.class);
        verify(businessRepository).searchLive(
                org.mockito.ArgumentMatchers.eq("bhopal"),
                org.mockito.ArgumentMatchers.eq("food"),
                org.mockito.ArgumentMatchers.eq(""),
                org.mockito.ArgumentMatchers.eq(0L),
                org.mockito.ArgumentMatchers.eq("chai"),
                any(),
                pageable.capture());
        assertEquals(PageRequest.of(0, 50), pageable.getValue());
    }

    /**
     * Covers lower-bound protection for invalid pagination arguments.
     *
     * <p>Act: request a negative page index and a page size of zero. Assert: the repository is
     * still called with the smallest valid page request (page 0, size 1), rather than receiving
     * values that could cause an invalid database query.
     */
    @Test
    void enforcesMinimumPageAndSizeForNegativeArguments() {
        given(businessRepository.searchLive(any(), any(), any(), anyLong(), any(), any(), any()))
                .willReturn(new PageImpl<>(List.of(), PageRequest.of(0, 1), 0));

        service.search("bhopal", null, null, null, -2, 0);

        verify(businessRepository).searchLive(
                any(), any(), any(), anyLong(), any(), any(),
                org.mockito.ArgumentMatchers.eq(PageRequest.of(0, 1)));
    }
}
