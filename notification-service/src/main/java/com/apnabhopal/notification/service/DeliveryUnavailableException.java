package com.apnabhopal.notification.service;

import org.springframework.http.HttpStatus;

/** The OTP could not be delivered. code: CIRCUIT_OPEN, PROVIDER_DOWN, PROVIDER_REJECTED. */
public class DeliveryUnavailableException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public DeliveryUnavailableException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}
