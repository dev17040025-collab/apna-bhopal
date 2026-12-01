package com.apnabhopal.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.apnabhopal.entity.OtpChannel;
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
import org.springframework.test.web.servlet.ResultActions;

/**
 * OTP login (email = free, and mobile). The real OTP is random, so tests store a known OTP (123456) directly.
 * Rules checked: validation, 60 s resend cooldown, 3 attempts, 5 min expiry, portal separation.
 */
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

    private void storeOtp(OtpChannel channel, String destination, String otp, LocalDateTime expiresAt) {
        otps.save(OtpToken.builder()
                .channel(channel).destination(destination)
                .otpHash(encoder.encode(otp)).expiresAt(expiresAt)
                .build());
    }

    private ResultActions post(String url, String json) throws Exception {
        return mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    // ---------- send-otp ----------

    @Test
    void sendOtpWithoutEmailOrMobileGives400() throws Exception {
        post("/api/auth/send-otp", "{\"role\":\"CLIENT\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Email ya 10 digit mobile number likhein"));
    }

    @Test
    void sendOtpWithBadEmailGives400() throws Exception {
        post("/api/auth/send-otp", "{\"email\":\"not-an-email\",\"role\":\"CLIENT\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Sahi email address likhein"));
    }

    @Test
    void sendOtpWithWrongMobileGives400() throws Exception {
        post("/api/auth/send-otp", "{\"mobile\":\"12345\",\"role\":\"OWNER\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Sahi 10 digit ka mobile number likhein"));
    }

    @Test
    void sendEmailOtpWorksAndResendWithin60sIsBlocked() throws Exception {
        post("/api/auth/send-otp", "{\"email\":\"Ravi@Example.com\",\"role\":\"CLIENT\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("OTP bhej diya gaya"));
        post("/api/auth/send-otp", "{\"email\":\"ravi@example.com\",\"role\":\"CLIENT\"}")
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("60 second baad dobara OTP maangein"));
    }

    @Test
    void sendMobileOtpStillWorks() throws Exception {
        post("/api/auth/send-otp", "{\"mobile\":\"9822000001\",\"role\":\"CLIENT\"}")
                .andExpect(status().isOk());
    }

    // ---------- verify-otp ----------

    @Test
    void correctEmailOtpLogsInAsOwner() throws Exception {
        storeOtp(OtpChannel.EMAIL, "owner1@example.com", "123456", LocalDateTime.now().plusMinutes(5));
        post("/api/auth/verify-otp", "{\"email\":\"Owner1@Example.com\",\"otp\":\"123456\",\"role\":\"OWNER\",\"name\":\"Asha\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.role").value("OWNER"))
                .andExpect(jsonPath("$.user.email").value("owner1@example.com"));
    }

    @Test
    void correctMobileOtpLogsIn() throws Exception {
        storeOtp(OtpChannel.SMS, "9822000002", "123456", LocalDateTime.now().plusMinutes(5));
        post("/api/auth/verify-otp", "{\"mobile\":\"9822000002\",\"otp\":\"123456\",\"role\":\"OWNER\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.mobile").value("9822000002"));
    }

    @Test
    void otpCannotBeUsedTwice() throws Exception {
        storeOtp(OtpChannel.EMAIL, "once@example.com", "123456", LocalDateTime.now().plusMinutes(5));
        String body = "{\"email\":\"once@example.com\",\"otp\":\"123456\",\"role\":\"CLIENT\"}";
        post("/api/auth/verify-otp", body).andExpect(status().isOk());
        post("/api/auth/verify-otp", body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Pehle OTP maangein"));
    }

    @Test
    void wrongOtpGives400() throws Exception {
        storeOtp(OtpChannel.EMAIL, "wrong@example.com", "123456", LocalDateTime.now().plusMinutes(5));
        post("/api/auth/verify-otp", "{\"email\":\"wrong@example.com\",\"otp\":\"654321\",\"role\":\"CLIENT\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Galat OTP"));
    }

    @Test
    void afterThreeWrongAttemptsEvenTheRightOtpIsBlocked() throws Exception {
        storeOtp(OtpChannel.EMAIL, "brute@example.com", "123456", LocalDateTime.now().plusMinutes(5));
        for (int i = 0; i < 3; i++) {
            post("/api/auth/verify-otp", "{\"email\":\"brute@example.com\",\"otp\":\"00000" + i + "\",\"role\":\"CLIENT\"}")
                    .andExpect(status().isBadRequest());
        }
        post("/api/auth/verify-otp", "{\"email\":\"brute@example.com\",\"otp\":\"123456\",\"role\":\"CLIENT\"}")
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("Bahut galat koshish, naya OTP maangein"));
    }

    @Test
    void expiredOtpGives400() throws Exception {
        storeOtp(OtpChannel.EMAIL, "late@example.com", "123456", LocalDateTime.now().minusMinutes(1));
        post("/api/auth/verify-otp", "{\"email\":\"late@example.com\",\"otp\":\"123456\",\"role\":\"CLIENT\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("OTP expire ho gaya, naya OTP maangein"));
    }

    // ---------- portals ----------

    @Test
    void unknownEmailCannotUseAdminLogin() throws Exception {
        post("/api/auth/check-login", "{\"email\":\"stranger@example.com\",\"role\":\"ADMIN\"}")
                .andExpect(status().isForbidden());
    }

    @Test
    void configuredAdminEmailCanUseAdminLogin() throws Exception {
        // app.admin.email=admin@test.com in application-test.properties
        post("/api/auth/check-login", "{\"email\":\"admin@test.com\",\"role\":\"ADMIN\"}")
                .andExpect(status().isOk());
    }
}
