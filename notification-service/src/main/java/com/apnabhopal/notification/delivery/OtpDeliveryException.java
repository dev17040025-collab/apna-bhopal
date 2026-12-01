package com.apnabhopal.notification.delivery;

public class OtpDeliveryException extends RuntimeException {

    private final boolean retryable;

    public OtpDeliveryException(String message, boolean retryable) {
        super(message);
        this.retryable = retryable;
    }

    public OtpDeliveryException(String message, boolean retryable, Throwable cause) {
        super(message, cause);
        this.retryable = retryable;
    }

    public boolean isRetryable() {
        return retryable;
    }
}
