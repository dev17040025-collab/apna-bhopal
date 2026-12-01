package com.apnabhopal.notification.api;

import com.apnabhopal.notification.delivery.OtpChannel;
import com.apnabhopal.notification.service.OtpDeliveryService;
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
public class OtpController {

    private final OtpDeliveryService service;

    public OtpController(OtpDeliveryService service) {
        this.service = service;
    }

    /** Main app calls this to deliver an OTP by email or SMS. */
    @PostMapping("/otp")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public OtpResponse send(@Valid @RequestBody OtpRequest request) {
        OtpChannel channel = OtpChannel.valueOf(request.channel());
        String provider = service.send(channel, request.destination(), request.otp(), request.clientIp());
        return new OtpResponse("SENT", channel.name(), provider);
    }

    /** Quick check: which provider is active and is the circuit breaker open? */
    @GetMapping("/ping")
    public Map<String, Object> ping() {
        return service.status();
    }
}
