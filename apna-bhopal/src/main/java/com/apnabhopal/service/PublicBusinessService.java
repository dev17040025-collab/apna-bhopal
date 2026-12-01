package com.apnabhopal.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.apnabhopal.dto.BusinessResponse;
import com.apnabhopal.dto.PageResponse;
import com.apnabhopal.entity.Business;
import com.apnabhopal.entity.BusinessStatus;
import com.apnabhopal.exception.ResourceNotFoundException;
import com.apnabhopal.repository.BusinessRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PublicBusinessService {

    private final BusinessRepository businessRepository;
    private final BusinessService businessService;

    @Transactional(readOnly = true)
    public PageResponse<BusinessResponse> search(String citySlug, String category, Long areaId,
                                                 String q, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        String cat = category == null ? "" : category.trim();
        String query = q == null ? "" : q.trim();
        String area = areaId == null ? "" : "x";

        Page<Business> result = businessRepository.searchLive(
                citySlug, cat, area, areaId == null ? 0L : areaId, query,
                LocalDate.now(), PageRequest.of(safePage, safeSize));

        return new PageResponse<>(
                result.getContent().stream().map(businessService::toResponse).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public BusinessResponse detail(String citySlug, String slug) {
        Business b = businessRepository
                .findByCity_SlugAndSlugAndStatus(citySlug, slug, BusinessStatus.LIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Business nahi mili"));
        return businessService.toResponse(b);
    }
}