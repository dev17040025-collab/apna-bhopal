package com.apnabhopal.notification.ratelimit;

import java.time.Duration;

/**
 * Sliding-window rate limiter. The in-memory version works for one instance;
 * a Redis version can implement this same interface when running several instances.
 */
public interface RateLimiter {

    /** Records one hit for the key if it is still under the limit. */
    Decision tryAcquire(String key, int limit, Duration window);

    record Decision(boolean allowed, long retryAfterSeconds) {
        public static Decision allow() {
            return new Decision(true, 0);
        }
    }
}
