package com.apnabhopal.controller;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.apnabhopal.dto.BannerResponse;
import com.apnabhopal.dto.ContactRequest;
import com.apnabhopal.dto.ContactResponse;
import com.apnabhopal.service.BannerService;
import com.apnabhopal.service.ContactService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicContentController {

    private final ContactService contactService;
    private final BannerService bannerService;

    @PostMapping("/contact")
    @ResponseStatus(HttpStatus.CREATED)
    public ContactResponse contact(@Valid @RequestBody ContactRequest req) {
        return contactService.create(req);
    }

    @GetMapping("/banners")
    public List<BannerResponse> banners(@RequestParam(required = false) String placement) {
        return bannerService.live(placement);
    }
}