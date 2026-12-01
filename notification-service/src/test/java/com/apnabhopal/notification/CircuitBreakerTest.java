package com.apnabhopal.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.apnabhopal.notification.resilience.CircuitBreaker;
import org.junit.jupiter.api.Test;

/** Plain unit test (no Spring): the breaker opens after N failures and closes after a success. */
class CircuitBreakerTest {

    @Test
    void opensAfterThresholdAndBlocksCalls() {
        CircuitBreaker breaker = new CircuitBreaker(3, 30);
        for (int i = 0; i < 3; i++) {
            assertTrue(breaker.tryPass());
            breaker.onFailure();
        }
        assertEquals(CircuitBreaker.State.OPEN, breaker.state());
        assertFalse(breaker.tryPass());
    }

    @Test
    void successResetsFailures() {
        CircuitBreaker breaker = new CircuitBreaker(3, 30);
        breaker.onFailure();
        breaker.onFailure();
        breaker.onSuccess();
        breaker.onFailure();
        assertEquals(CircuitBreaker.State.CLOSED, breaker.state());
    }
}
