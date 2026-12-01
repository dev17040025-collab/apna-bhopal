package com.apnabhopal.dto;

import java.util.List;

public record HomeResponse(List<BusinessResponse> featured, List<BusinessResponse> latest, List<BannerResponse> banners) {}