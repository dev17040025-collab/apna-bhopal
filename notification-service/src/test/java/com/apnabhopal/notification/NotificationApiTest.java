package com.apnabhopal.notification;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Default config: console provider (supports EMAIL and SMS) + dev API key. */
@SpringBootTest
@AutoConfigureMockMvc
class NotificationApiTest {

    private static final String KEY_HEADER = "X-Internal-Api-Key";
    private static final String KEY = "dev-only-notification-key";

    @Autowired
    MockMvc mockMvc;

    private static String body(String channel, String destination, String ip) {
        return "{\"channel\":\"" + channel + "\",\"destination\":\"" + destination
                + "\",\"otp\":\"123456\",\"clientIp\":\"" + ip + "\"}";
    }

    private org.springframework.test.web.servlet.ResultActions send(String json) throws Exception {
        return mockMvc.perform(post("/internal/otp").header(KEY_HEADER, KEY)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void callWithoutApiKeyGives401() throws Exception {
        mockMvc.perform(get("/internal/ping"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void pingWithKeyShowsProvider() throws Exception {
        mockMvc.perform(get("/internal/ping").header(KEY_HEADER, KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("console"))
                .andExpect(jsonPath("$.email").value(true))
                .andExpect(jsonPath("$.circuit").value("CLOSED"));
    }

    @Test
    void emailOtpIsAccepted() throws Exception {
        send(body("EMAIL", "Ravi.Test@Example.com", "10.0.0.1"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("SENT"))
                .andExpect(jsonPath("$.channel").value("EMAIL"))
                .andExpect(jsonPath("$.provider").value("console"));
    }

    @Test
    void smsOtpIsAccepted() throws Exception {
        send(body("SMS", "9876500001", "10.0.0.2"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.channel").value("SMS"));
    }

    @Test
    void badEmailGives400() throws Exception {
        send(body("EMAIL", "not-an-email", "10.0.0.3"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION"));
    }

    @Test
    void badMobileGives400() throws Exception {
        send(body("SMS", "12345", "10.0.0.4"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION"));
    }

    @Test
    void unknownChannelGives400() throws Exception {
        send(body("PIGEON", "a@b.com", "10.0.0.5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION"));
    }

    @Test
    void sixthOtpForSameEmailInOneHourIsRateLimited() throws Exception {
        for (int i = 0; i < 5; i++) {
            send(body("EMAIL", "limit@example.com", "10.0.1." + i)).andExpect(status().isAccepted());
        }
        send(body("EMAIL", "limit@example.com", "10.0.1.9"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RATE_LIMITED"))
                .andExpect(header().exists("Retry-After"));
    }

    @Test
    void sameEmailDifferentCaseCountsAsOneDestination() throws Exception {
        for (int i = 0; i < 5; i++) {
            send(body("EMAIL", i % 2 == 0 ? "Case@Example.com" : "case@example.com", "10.0.2." + i))
                    .andExpect(status().isAccepted());
        }
        send(body("EMAIL", "CASE@EXAMPLE.COM", "10.0.2.9")).andExpect(status().isTooManyRequests());
    }

    @Test
    void twentyFirstRequestFromOneIpIsRateLimited() throws Exception {
        for (int i = 0; i < 20; i++) {
            send(body("EMAIL", "ip" + i + "@example.com", "10.9.9.9")).andExpect(status().isAccepted());
        }
        send(body("EMAIL", "ip-last@example.com", "10.9.9.9"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RATE_LIMITED"));
    }
}
