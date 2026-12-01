package com.apnabhopal.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.apnabhopal.dto.HomeResponse;
import com.apnabhopal.service.HomeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class HomeController {

    private final HomeService service;

    @GetMapping("/api/public/{citySlug}/home")
    public HomeResponse home(@PathVariable String citySlug) {
        return service.home(citySlug);
    }
}