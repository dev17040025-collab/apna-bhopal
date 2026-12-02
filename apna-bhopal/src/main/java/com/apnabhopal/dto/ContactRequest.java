package com.apnabhopal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank(message = "Apna naam likhein")
        @Size(min = 2, max = 80, message = "Naam 2 se 80 akshar ka likhein")
        String name,

        @NotBlank(message = "Sahi email likhein")
        @Email(message = "Sahi email likhein")
        @Size(max = 120, message = "Sahi email likhein")
        String email,

        @NotBlank(message = "Message likhein")
        @Size(min = 5, max = 1000, message = "Message 5 se 1000 akshar ka likhein")
        String message) {}
