package com.apnabhopal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record BannerRequest(
        @NotBlank(message = "Banner ka title likhein")
        @Size(max = 120, message = "Title 120 akshar se chhota rakhein")
        String title,

        @NotBlank(message = "Image URL likhein")
        @Size(max = 255, message = "Image URL 255 akshar se chhota rakhein")
        String imageUrl,

        @Size(max = 255, message = "Link 255 akshar se chhota rakhein")
        String linkUrl,

        @Pattern(regexp = "(?i)^(HOME|CATEGORY)?$", message = "placement HOME ya CATEGORY hona chahiye")
        String placement,

        LocalDate startDate,
        LocalDate endDate,
        Boolean active) {}
