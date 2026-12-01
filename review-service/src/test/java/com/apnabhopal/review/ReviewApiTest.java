package com.apnabhopal.review;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.apnabhopal.review.client.BusinessClient;
import com.apnabhopal.review.dto.BusinessInfo;
import com.apnabhopal.review.exception.ApiException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Review (Enrollment-type) service tests. The business service is replaced by a mock,
 * so these tests run without the main app or MySQL.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReviewApiTest {

    private static final String SECRET = "test-only-secret-key-that-is-at-least-32-characters";

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    BusinessClient businessClient;

    /** Same kind of token the business service creates after OTP login. */
    private static String bearer(long userId, String name, String role) {
        String jwt = Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .claim("name", name)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 600_000))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();
        return "Bearer " + jwt;
    }

    private static String review(int rating, String comment) {
        return "{\"rating\":" + rating + ",\"comment\":\"" + comment + "\"}";
    }

    @Test
    void reviewsOfUnknownBusinessGive404() throws Exception {
        given(businessClient.findLive("bhopal", "nahi-hai"))
                .willThrow(new ApiException(HttpStatus.NOT_FOUND, "Business nahi mili"));
        mockMvc.perform(get("/api/public/bhopal/businesses/nahi-hai/reviews"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Business nahi mili"));
    }

    @Test
    void writingReviewNeedsLogin() throws Exception {
        mockMvc.perform(post("/api/user/bhopal/businesses/any/reviews")
                        .contentType(MediaType.APPLICATION_JSON).content(review(5, "x")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ratingSevenIsRejected() throws Exception {
        mockMvc.perform(post("/api/user/bhopal/businesses/any/reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1, "Asha", "CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON).content(review(7, "x")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Rating 1 se 5 ke beech honi chahiye"));
    }

    @Test
    void enrollCheckAndMyListFlow() throws Exception {
        given(businessClient.findLive("bhopal", "chai-point"))
                .willReturn(new BusinessInfo(10L, 99L, "Chai Point", "LIVE"));
        String user = bearer(5, "Ravi", "CLIENT");

        // before: not reviewed ("not enrolled")
        mockMvc.perform(get("/api/user/bhopal/businesses/chai-point/reviews/mine").header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewed").value(false));

        // "enroll": write a review
        mockMvc.perform(post("/api/user/bhopal/businesses/chai-point/reviews").header(HttpHeaders.AUTHORIZATION, user)
                        .contentType(MediaType.APPLICATION_JSON).content(review(4, "Achhi chai")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("Ravi"))
                .andExpect(jsonPath("$.rating").value(4));

        // "already enrolled?" -> yes
        mockMvc.perform(get("/api/user/bhopal/businesses/chai-point/reviews/mine").header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewed").value(true))
                .andExpect(jsonPath("$.review.rating").value(4));

        // writing again updates, does not duplicate
        mockMvc.perform(post("/api/user/bhopal/businesses/chai-point/reviews").header(HttpHeaders.AUTHORIZATION, user)
                        .contentType(MediaType.APPLICATION_JSON).content(review(5, "Aur bhi achhi")))
                .andExpect(status().isOk());

        // "enrollments by student"
        mockMvc.perform(get("/api/user/reviews").header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].businessName").value("Chai Point"))
                .andExpect(jsonPath("$[0].rating").value(5));

        // public list
        mockMvc.perform(get("/api/public/bhopal/businesses/chai-point/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.average").value(5.0));
    }

    @Test
    void ownerCannotReviewOwnShop() throws Exception {
        given(businessClient.findLive("bhopal", "my-shop"))
                .willReturn(new BusinessInfo(20L, 7L, "My Shop", "LIVE"));
        mockMvc.perform(post("/api/user/bhopal/businesses/my-shop/reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(7, "Owner", "OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(review(5, "Best")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Apni khud ki shop ka review nahi de sakte"));
    }

    @Test
    void internalDeleteNeedsKey() throws Exception {
        mockMvc.perform(delete("/internal/reviews/business/123"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/internal/reviews/business/123").header(BusinessClient.KEY_HEADER, "test-internal-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted").value(0));
    }
}
