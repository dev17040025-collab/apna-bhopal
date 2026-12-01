package com.apnabhopal.repository;

import com.apnabhopal.entity.City;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CityRepository extends JpaRepository<City, Long> {
    Optional<City> findBySlug(String slug);
    List<City> findByActiveTrueOrderByNameAsc();
}