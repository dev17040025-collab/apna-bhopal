package com.apnabhopal.controller;

import com.apnabhopal.entity.Business;
import com.apnabhopal.entity.BusinessStatus;
import com.apnabhopal.exception.ApiException;
import com.apnabhopal.exception.ResourceNotFoundException;
import com.apnabhopal.repository.BusinessRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * For other services only (not browsers). review-service asks here:
 * does this business exist, is it LIVE, who owns it? Needs header X-Internal-Api-Key = app.internal-key.
 */
@RestController
@RequestMapping("/api/internal/businesses")
public class InternalBusinessController {

    private final BusinessRepository businessRepository;
    private final byte[] internalKey;

    public InternalBusinessController(BusinessRepository businessRepository,
                                      @Value("${app.internal-key}") String internalKey) {
        this.businessRepository = businessRepository;
        this.internalKey = internalKey.getBytes(StandardCharsets.UTF_8);
    }

    @GetMapping("/{citySlug}/{slug}")
    @Transactional(readOnly = true)
    public Map<String, Object> liveBusiness(@RequestHeader(value = "X-Internal-Api-Key", required = false) String key,
                                            @PathVariable String citySlug, @PathVariable String slug) {
        if (key == null || !MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8), internalKey)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Internal key galat hai");
        }
        Business b = businessRepository.findByCity_SlugAndSlugAndStatus(citySlug, slug, BusinessStatus.LIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Business nahi mili"));
        return Map.of("id", b.getId(), "ownerId", b.getOwner().getId(),
                "name", b.getName(), "status", b.getStatus().name());
    }
}
