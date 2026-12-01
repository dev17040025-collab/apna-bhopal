package com.apnabhopal.service;

import com.apnabhopal.dto.AreaResponse;
import com.apnabhopal.dto.CityResponse;
import com.apnabhopal.entity.City;
import com.apnabhopal.exception.ResourceNotFoundException;
import com.apnabhopal.repository.AreaRepository;
import com.apnabhopal.repository.CityRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CityService {

    private final CityRepository cityRepository;
    private final AreaRepository areaRepository;

    public List<CityResponse> getActiveCities() {
        return cityRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(c -> new CityResponse(c.getId(), c.getName(), c.getSlug(), c.getState()))
                .toList();
    }

    public List<AreaResponse> getAreas(String citySlug) {
        City city = cityRepository.findBySlug(citySlug)
                .filter(City::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Sheher nahi mila"));
        return areaRepository.findByCityIdOrderByNameAsc(city.getId()).stream()
                .map(a -> new AreaResponse(a.getId(), a.getName()))
                .toList();
    }
}