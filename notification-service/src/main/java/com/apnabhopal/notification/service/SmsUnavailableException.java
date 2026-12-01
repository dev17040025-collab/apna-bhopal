package com.apnabhopal.notification.service;

import org.springframework.http.HttpStatus;

/** The SMS could not be sent. code: CIRCUIT_OPEN, PROVIDER_DOWN or PROVIDER_REJECTED. */
public class SmsUnavailableException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public SmsUnavailableException(HttpStatus status, String code, String message) {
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
