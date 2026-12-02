package com.apnabhopal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Owner's add/edit business form. BusinessService.apply() checks the finer rules (phone format, min lengths). */
public record BusinessRequest(
        @NotNull(message = "Area chunein")
        Long areaId,

        Long categoryId,

        @Size(max = 80, message = "Category 80 akshar se chhoti rakhein")
        String customCategory,

        @NotBlank(message = "Business ka naam likhein")
        @Size(max = 120, message = "Naam 120 akshar se chhota rakhein")
        String name,

        @NotBlank(message = "Kam se kam 15 akshar ka description likhein")
        @Size(max = 2000, message = "Description 2000 akshar se chhota rakhein")
        String description,

        @NotBlank(message = "Sahi 10 digit ka mobile number likhein")
        @Size(max = 15, message = "Sahi 10 digit ka mobile number likhein")
        String phone,

        @Size(max = 15, message = "Sahi 10 digit ka WhatsApp number likhein")
        String whatsapp,

        @Size(max = 255, message = "Address 255 akshar se chhota rakhein")
        String address,

        @Size(max = 100, message = "Timing 100 akshar se chhoti rakhein")
        String timing) {}
