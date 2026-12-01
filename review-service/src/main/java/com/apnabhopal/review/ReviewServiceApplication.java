package com.apnabhopal.review;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * review-service (port 8082): the "Enrollment"-type microservice of Apna Bhopal.
 * Stores reviews in its own database and calls the business service (port 8081)
 * to check that a business exists, is LIVE, and who owns it.
 */
@SpringBootApplication
public class ReviewServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReviewServiceApplication.class, args);
    }
}
