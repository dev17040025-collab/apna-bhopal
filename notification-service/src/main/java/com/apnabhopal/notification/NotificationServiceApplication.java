package com.apnabhopal.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * notification-service (port 8083): sends OTP SMS for the Apna Bhopal main app.
 * Only the main app should call it (POST /internal/sms/otp with the X-Internal-Api-Key header).
 */
@SpringBootApplication
@EnableScheduling
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
