package com.apnabhopal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectRequest(
        @NotBlank(message = "Reject karne ka karan kam se kam 5 akshar ka likho")
        @Size(min = 5, max = 255, message = "Karan 5 se 255 akshar ka likho")
        String reason) {}
