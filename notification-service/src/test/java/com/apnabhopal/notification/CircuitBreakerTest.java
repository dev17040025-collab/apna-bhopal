package com.apnabhopal.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.apnabhopal.notification.resilience.CircuitBreaker;
import org.junit.jupiter.api.Test;

/** Plain unit tests (no Spring) for the circuit breaker states. */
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
        assertTrue(breaker.secondsUntilRetry() > 0);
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

    @Test
    void halfOpenAllowsOneTrialThenClosesOnSuccess() throws Exception {
        CircuitBreaker breaker = new CircuitBreaker(1, 1); // opens after 1 failure, for 1 second
        breaker.onFailure();
        assertEquals(CircuitBreaker.State.OPEN, breaker.state());
        Thread.sleep(1100);
        assertTrue(breaker.tryPass());          // first call after the wait = trial (HALF_OPEN)
        assertFalse(breaker.tryPass());         // second call waits for the trial result
        breaker.onSuccess();
        assertEquals(CircuitBreaker.State.CLOSED, breaker.state());
    }

    @Test
    void failedTrialOpensAgain() throws Exception {
        CircuitBreaker breaker = new CircuitBreaker(1, 1);
        breaker.onFailure();
        Thread.sleep(1100);
        assertTrue(breaker.tryPass());
        breaker.onFailure();
        assertEquals(CircuitBreaker.State.OPEN, breaker.state());
        assertFalse(breaker.tryPass());
    }
}
