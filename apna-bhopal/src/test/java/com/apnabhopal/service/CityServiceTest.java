package com.apnabhopal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;

import com.apnabhopal.entity.Area;
import com.apnabhopal.entity.City;
import com.apnabhopal.exception.ResourceNotFoundException;
import com.apnabhopal.repository.AreaRepository;
import com.apnabhopal.repository.CityRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for resolving areas through a city slug.
 *
 * <p>The city and area repositories are mocked to model active and inactive city records without
 * setting up persistence. These cases also document that unavailable cities are hidden from the
 * caller rather than exposing their associated areas.
 */
@ExtendWith(MockitoExtension.class)
class CityServiceTest {

    /** Returns the city record used to decide whether an area lookup is allowed. */
    @Mock
    private CityRepository cityRepository;

    /** Returns the areas only after the city has passed the active-city check. */
    @Mock
    private AreaRepository areaRepository;

    /** Service under test with both repositories supplied as mocks. */
    @InjectMocks
    private CityService service;

    /**
     * Covers successful area lookup for an active city.
     *
     * <p>Arrange: resolve the supplied slug to an active city with ID 5 and return one area for
     * that ID. Act: request areas using the slug. Assert: the service returns the area's name,
     * showing that it uses the resolved city ID to query the area repository.
     */
    @Test
    void returnsAreasForAnActiveCity() {
        City city = City.builder().id(5L).name("Bhopal").slug("bhopal").active(true).build();
        given(cityRepository.findBySlug("bhopal")).willReturn(Optional.of(city));
        given(areaRepository.findByCityIdOrderByNameAsc(5L)).willReturn(List.of(
                Area.builder().id(1L).city(city).name("Arera Colony").build()));

        var areas = service.getAreas("bhopal");

        assertEquals(1, areas.size());
        assertEquals("Arera Colony", areas.get(0).name());
    }

    /**
     * Covers the privacy/availability rule for inactive cities.
     *
     * <p>Arrange: return an inactive city for a valid slug. Act: request its areas. Assert: the
     * service raises the same not-found type used for unavailable resources and makes no calls
     * to the area repository, so hidden city data is not traversed or returned.
     */
    @Test
    void hidesInactiveOrMissingCityAndDoesNotQueryItsAreas() {
        City inactiveCity = City.builder().id(5L).slug("bhopal").active(false).build();
        given(cityRepository.findBySlug("bhopal")).willReturn(Optional.of(inactiveCity));

        assertThrows(ResourceNotFoundException.class, () -> service.getAreas("bhopal"));
        org.mockito.Mockito.verifyNoInteractions(areaRepository);
    }
}
