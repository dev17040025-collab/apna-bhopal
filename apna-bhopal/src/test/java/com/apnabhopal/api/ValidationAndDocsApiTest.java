package com.apnabhopal.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Bean Validation (@Valid) returns 400 + {"error"}; Swagger/OpenAPI docs are served. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ValidationAndDocsApiTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void emptyContactFormGives400WithMessage() throws Exception {
        mockMvc.perform(post("/api/public/contact").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void contactWithBadEmailGives400() throws Exception {
        mockMvc.perform(post("/api/public/contact").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ravi\",\"email\":\"not-an-email\",\"message\":\"Hello there team\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Sahi email likhein"));
    }

    @Test
    void fiveDigitOtpIsRejectedBeforeAnyLookup() throws Exception {
        mockMvc.perform(post("/api/auth/verify-otp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"someone@example.com\",\"otp\":\"12345\",\"role\":\"CLIENT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("6 digit ka OTP likhein"));
    }

    @Test
    void openApiDocsAreAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Apna Bhopal - Business Service API"));
    }
}
