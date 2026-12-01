package com.apnabhopal.notification.service;

/** 400 with a code: VALIDATION (bad email/mobile) or CHANNEL_NOT_SUPPORTED. */
public class InvalidRequestException extends RuntimeException {

    private final String code;

    public InvalidRequestException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
