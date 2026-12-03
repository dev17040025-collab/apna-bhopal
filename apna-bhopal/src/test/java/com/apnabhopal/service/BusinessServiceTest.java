package com.apnabhopal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.apnabhopal.client.ReviewServiceClient;
import com.apnabhopal.dto.BusinessRequest;
import com.apnabhopal.entity.Area;
import com.apnabhopal.entity.Business;
import com.apnabhopal.entity.City;
import com.apnabhopal.exception.ApiException;
import com.apnabhopal.repository.AppUserRepository;
import com.apnabhopal.repository.AreaRepository;
import com.apnabhopal.repository.BusinessRepository;
import com.apnabhopal.repository.CategoryRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

/**
 * Unit tests for business-listing validation and normalization.
 *
 * <p>Repositories, file storage, and the review-service client are mocked so each scenario is
 * isolated from a database, filesystem, or network. The successful-create test captures the
 * exact entity sent to persistence; the rejection tests verify that invalid requests stop before
 * unrelated lookups or writes.
 */
@ExtendWith(MockitoExtension.class)
class BusinessServiceTest {

    /** Captures the business entity created by the service for persistence. */
    @Mock
    private BusinessRepository businessRepository;

    /** Supplies the area and parent-city state used to validate a requested listing location. */
    @Mock
    private AreaRepository areaRepository;

    /** Mocked because category lookup should occur only after earlier validation succeeds. */
    @Mock
    private CategoryRepository categoryRepository;

    /** Constructor dependency not needed for the scenarios in this test class. */
    @Mock
    private AppUserRepository userRepository;

    /** Prevents image operations from touching the real filesystem during service tests. */
    @Mock
    private FileStorageService fileStorageService;

    /** Prevents cross-service HTTP calls while keeping service construction complete. */
    @Mock
    private ReviewServiceClient reviewServiceClient;

    /** Service under test, constructed with all mocked collaborators. */
    @InjectMocks
    private BusinessService service;

    /**
     * Covers a valid listing creation when the first generated slug is already taken.
     *
     * <p>Arrange: return an active city through the requested area, mark {@code chai-point} as
     * occupied and {@code chai-point-2} as free, and make save return the entity it receives.
     * Act: submit a phone with a country prefix and a request containing padded fields. Assert:
     * an {@link ArgumentCaptor} reads the actual persisted entity and confirms the unique slug,
     * normalized ten-digit phone, trimmed business name, and selected area.
     */
    @Test
    void createNormalizesPhoneAndAddressAndChoosesUnusedCitySlug() {
        City city = City.builder().id(4L).name("Bhopal").slug("bhopal").active(true).build();
        Area area = Area.builder().id(7L).city(city).name("Arera Colony").build();
        given(areaRepository.findById(7L)).willReturn(Optional.of(area));
        given(businessRepository.existsByCityIdAndSlug(4L, "chai-point")).willReturn(true);
        given(businessRepository.existsByCityIdAndSlug(4L, "chai-point-2")).willReturn(false);
        given(businessRepository.save(any(Business.class))).willAnswer(invocation -> {
            Business saved = invocation.getArgument(0);
            saved.setId(12L);
            return saved;
        });

        service.create(9L, validRequest("+91 98220 00000", null));

        ArgumentCaptor<Business> saved = ArgumentCaptor.forClass(Business.class);
        verify(businessRepository).save(saved.capture());
        assertEquals("chai-point-2", saved.getValue().getSlug());
        assertEquals("9822000000", saved.getValue().getPhone());
        assertEquals("Chai Point", saved.getValue().getName());
        assertEquals("Arera Colony", saved.getValue().getArea().getName());
    }

    /**
     * Covers fail-fast validation for an invalid mobile number.
     *
     * <p>Act: try to create a listing with a number that is too short. Assert: the service
     * returns HTTP 400 and Mockito confirms that no business entity was saved. The latter check
     * protects against implementations that report an error only after writing bad data.
     */
    @Test
    void rejectsInvalidMobileBeforeSavingListing() {
        ApiException error = assertThrows(ApiException.class,
                () -> service.create(9L, validRequest("12345", null)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verify(businessRepository, never()).save(any(Business.class));
    }

    /**
     * Covers location validation when an area belongs to an inactive city.
     *
     * <p>Arrange: return the requested area but mark its parent city inactive. Act: attempt
     * creation with an otherwise valid mobile number. Assert: creation fails, category lookup
     * does not begin, and no listing is persisted. This documents the required validation order.
     */
    @Test
    void rejectsUnavailableCityBeforeCategoryOrPersistenceLookup() {
        City inactive = City.builder().id(4L).name("Bhopal").slug("bhopal").active(false).build();
        given(areaRepository.findById(7L)).willReturn(
                Optional.of(Area.builder().id(7L).city(inactive).name("Arera").build()));

        assertThrows(ApiException.class, () -> service.create(9L, validRequest("9822000000", null)));

        verify(categoryRepository, never()).findById(any());
        verify(businessRepository, never()).save(any(Business.class));
    }

    /**
     * Builds a baseline request with valid listing details.
     *
     * <p>Tests vary the phone or category ID while reusing the same area, name, description, and
     * padded address/hours. Keeping this fixture in one place prevents unrelated setup changes
     * from obscuring the behavior under test.
     */
    private static BusinessRequest validRequest(String phone, Long categoryId) {
        return new BusinessRequest(7L, categoryId, "Food", "Chai Point",
                "Fresh tea and snacks prepared every day.", phone, null, "  Main Road  ", "  9am - 9pm ");
    }
}
