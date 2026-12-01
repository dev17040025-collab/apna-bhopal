package com.apnabhopal.dto;

public record BusinessRequest(Long areaId, Long categoryId, String customCategory, String name,
                              String description, String phone, String whatsapp, String address, String timing) {}