package com.apnabhopal.notification.api;

import com.apnabhopal.notification.service.OtpSmsService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal")
public class OtpSmsController {

    private final OtpSmsService service;

    public OtpSmsController(OtpSmsService service) {
        this.service = service;
    }

    @PostMapping("/sms/otp")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public OtpSmsResponse sendOtp(@Valid @RequestBody OtpSmsRequest request) {
        String provider = service.sendOtp(request.mobile(), request.otp(), request.clientIp());
        return new OtpSmsResponse("SENT", provider);
    }

    /** Quick check: which provider is active and is the circuit breaker open? */
    @GetMapping("/ping")
    public Map<String, Object> ping() {
        return service.status();
    }
}
