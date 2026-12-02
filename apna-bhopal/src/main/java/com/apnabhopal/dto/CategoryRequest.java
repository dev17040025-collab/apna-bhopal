package com.apnabhopal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Category ka naam likhein")
        @Size(max = 60, message = "Naam 60 akshar se chhota rakhein")
        String name,

        @Size(max = 16, message = "Icon chhota rakhein (ek emoji)")
        String icon,

        Boolean active) {}
