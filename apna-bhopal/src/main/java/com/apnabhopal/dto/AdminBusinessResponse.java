package com.apnabhopal.dto;

public record AdminBusinessResponse(BusinessResponse business, Long ownerId, String ownerName, String ownerMobile) {}