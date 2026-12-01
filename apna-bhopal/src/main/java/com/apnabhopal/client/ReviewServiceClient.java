package com.apnabhopal.client;

import java.net.http.HttpClient;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Calls review-service (port 8082). Used when a listing is deleted, so its reviews are removed too.
 * Best effort: if review-service is down the delete still succeeds (orphan reviews are never shown,
 * because review-service checks the business before listing reviews).
 */
@Component
@Slf4j
public class ReviewServiceClient {

    private final boolean enabled;
    private final RestClient restClient;

    public ReviewServiceClient(@Value("${app.review-service.enabled:true}") boolean enabled,
                               @Value("${app.review-service.url:http://127.0.0.1:8082}") String baseUrl,
                               @Value("${app.internal-key}") String internalKey) {
        this.enabled = enabled;
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeader("X-Internal-Api-Key", internalKey)
                .build();
    }

    public void deleteReviewsForBusiness(Long businessId) {
        if (!enabled) {
            return;
        }
        try {
            restClient.delete().uri("/internal/reviews/business/{id}", businessId).retrieve().toBodilessEntity();
        } catch (Exception e) {
            log.warn("Could not delete reviews of business {} in review-service: {}", businessId, e.getMessage());
        }
    }
}
