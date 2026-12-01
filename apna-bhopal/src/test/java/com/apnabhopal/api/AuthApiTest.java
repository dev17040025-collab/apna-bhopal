package com.apnabhopal.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.apnabhopal.entity.OtpToken;
import com.apnabhopal.repository.OtpTokenRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** OTP login flow. The real OTP is random, so the test stores a known OTP (123456) directly. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    OtpTokenRepository otps;
    @Autowired
    PasswordEncoder encoder;

    private void storeOtp(String mobile, String otp) {
        otps.save(OtpToken.builder()
                .mobile(mobile)
                .otpHash(encoder.encode(otp))
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .build());
    }

    @Test
    void sendOtpWithWrongMobileGives400() throws Exception {
        mockMvc.perform(post("/api/auth/send-otp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"12345\",\"role\":\"OWNER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Sahi 10 digit ka mobile number likhein"));
    }

    @Test
    void sendOtpWorksInDevMode() throws Exception {
        mockMvc.perform(post("/api/auth/send-otp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"9822000001\",\"role\":\"CLIENT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("OTP bhej diya gaya"));
    }

    @Test
    void correctOtpLogsInAsOwner() throws Exception {
        storeOtp("9822000002", "123456");
        mockMvc.perform(post("/api/auth/verify-otp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"9822000002\",\"otp\":\"123456\",\"role\":\"OWNER\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.role").value("OWNER"));
    }

    @Test
    void wrongOtpGives400() throws Exception {
        storeOtp("9822000003", "123456");
        mockMvc.perform(post("/api/auth/verify-otp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"9822000003\",\"otp\":\"654321\",\"role\":\"CLIENT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Galat OTP"));
    }

    @Test
    void normalNumberCannotUseAdminLogin() throws Exception {
        mockMvc.perform(post("/api/auth/check-login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"9822000004\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
    }
}
