package com.apnabhopal.dto;

import java.time.LocalDate;
public record FeaturedRequest(boolean featured, LocalDate until) {}