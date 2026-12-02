package com.apnabhopal.controller;

import jakarta.validation.Valid;
import com.apnabhopal.dto.AuthResponse;
import com.apnabhopal.dto.FirebaseLoginRequest;
import com.apnabhopal.dto.SendOtpRequest;
import com.apnabhopal.dto.UserResponse;
import com.apnabhopal.dto.VerifyOtpRequest;
import com.apnabhopal.service.AuthService;
import com.apnabhopal.service.FirebaseTokenService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final FirebaseTokenService firebase;

    @PostMapping("/send-otp")
    public Map<String, String> sendOtp(@Valid @RequestBody SendOtpRequest req, HttpServletRequest request) {
        // client IP goes to notification-service for per-IP rate limiting
        authService.sendOtp(req, request.getRemoteAddr());
        return Map.of("message", "OTP bhej diya gaya");
    }

    /** Frontend poochta hai: login Firebase se hoga ya purane OTP se. */
    @GetMapping("/config")
    public Map<String, Object> config() {
        if (firebase.isEnabled()) {
            return Map.of("mode", "firebase", "firebase", firebase.webConfig());
        }
        return Map.of("mode", "otp");
    }

    /** SMS bhejne se pehle: kya ye number is login page (Customer/Owner/Admin) par chalega? */
    @PostMapping("/check-login")
    public Map<String, String> checkLogin(@Valid @RequestBody SendOtpRequest req) {
        authService.checkLogin(req);
        return Map.of("message", "ok");
    }

    @PostMapping("/firebase-login")
    public AuthResponse firebaseLogin(@Valid @RequestBody FirebaseLoginRequest req) {
        return authService.firebaseLogin(req);
    }

    @PostMapping("/verify-otp")
    public AuthResponse verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        return authService.verifyOtp(req);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Long userId) {
        return authService.me(userId);
    }
}