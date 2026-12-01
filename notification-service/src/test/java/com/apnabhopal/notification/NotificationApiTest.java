package com.apnabhopal.notification;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Runs with the default config: console provider + dev API key. */
@SpringBootTest
@AutoConfigureMockMvc
class NotificationApiTest {

    private static final String KEY_HEADER = "X-Internal-Api-Key";
    private static final String KEY = "dev-only-notification-key";

    @Autowired
    MockMvc mockMvc;

    private static String body(String mobile, String ip) {
        return "{\"mobile\":\"" + mobile + "\",\"otp\":\"123456\",\"clientIp\":\"" + ip + "\"}";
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
                .andExpect(jsonPath("$.circuit").value("CLOSED"));
    }

    @Test
    void validOtpIsAccepted() throws Exception {
        mockMvc.perform(post("/internal/sms/otp").header(KEY_HEADER, KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(body("9876500001", "10.0.0.1")))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("SENT"))
                .andExpect(jsonPath("$.provider").value("console"));
    }

    @Test
    void wrongMobileGives400() throws Exception {
        mockMvc.perform(post("/internal/sms/otp").header(KEY_HEADER, KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(body("12345", "10.0.0.2")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION"));
    }

    @Test
    void sixthOtpInOneHourIsRateLimited() throws Exception {
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/internal/sms/otp").header(KEY_HEADER, KEY)
                            .contentType(MediaType.APPLICATION_JSON).content(body("9876500002", "10.0.0.3")))
                    .andExpect(status().isAccepted());
        }
        mockMvc.perform(post("/internal/sms/otp").header(KEY_HEADER, KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(body("9876500002", "10.0.0.3")))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RATE_LIMITED"));
    }
}
