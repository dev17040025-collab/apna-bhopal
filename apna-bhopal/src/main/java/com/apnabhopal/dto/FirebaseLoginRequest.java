package com.apnabhopal.dto;

import jakarta.validation.constraints.NotBlank;

public record FirebaseLoginRequest(
        @NotBlank(message = "Firebase token missing hai")
        String idToken,

        String name,
        String role) {}
