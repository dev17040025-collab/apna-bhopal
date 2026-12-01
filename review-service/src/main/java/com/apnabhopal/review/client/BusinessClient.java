package com.apnabhopal.review.client;

import com.apnabhopal.review.dto.BusinessInfo;
import com.apnabhopal.review.exception.ApiException;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Service-to-service call: review-service -> business service (like Enrollment -> Course).
 * Asks: does this business exist, is it LIVE, who is the owner?
 */
@Component
public class BusinessClient {

    public static final String KEY_HEADER = "X-Internal-Api-Key";

    private final RestClient client;

    public BusinessClient(@Value("${app.business-service.url}") String baseUrl,
                          @Value("${app.internal-key}") String internalKey) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeader(KEY_HEADER, internalKey)
                .build();
    }

    public BusinessInfo findLive(String citySlug, String slug) {
        try {
            BusinessInfo info = client.get()
                    .uri("/api/internal/businesses/{city}/{slug}", citySlug, slug)
                    .retrieve()
                    .body(BusinessInfo.class);
            if (info == null) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Business nahi mili");
            }
            return info;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Business nahi mili");
        } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Business service ne mana kar diya (dono services mein INTERNAL_API_KEY same rakhein)");
        } catch (ResourceAccessException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Business service (port 8081) se connect nahi ho paya, kya wo chal rahi hai?");
        } catch (RestClientException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Business service se sahi jawab nahi mila");
        }
    }
}
