package com.apnabhopal.notification.api;

import com.apnabhopal.notification.service.RateLimitedException;
import com.apnabhopal.notification.service.SmsUnavailableException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Every error is JSON: {"error": "...", "code": "..."} so the main app can show a clear message. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static ResponseEntity<Map<String, Object>> body(HttpStatus status, String code, String msg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("error", msg);
        m.put("code", code);
        return ResponseEntity.status(status).body(m);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> invalid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage())
                .findFirst().orElse("Galat data");
        return body(HttpStatus.BAD_REQUEST, "VALIDATION", msg);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> badJson(Exception e) {
        return body(HttpStatus.BAD_REQUEST, "VALIDATION", "Galat ya khali JSON bheja gaya");
    }

    @ExceptionHandler(RateLimitedException.class)
    public ResponseEntity<Map<String, Object>> rateLimited(RateLimitedException e) {
        ResponseEntity<Map<String, Object>> r = body(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMITED", e.getMessage());
        r.getBody().put("retryAfterSeconds", e.getRetryAfterSeconds());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(e.getRetryAfterSeconds()))
                .body(r.getBody());
    }

    @ExceptionHandler(SmsUnavailableException.class)
    public ResponseEntity<Map<String, Object>> unavailable(SmsUnavailableException e) {
        return body(e.getStatus(), e.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> other(Exception e) {
        log.error("Unexpected error", e);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL", "notification-service mein gadbad hui");
    }
}
