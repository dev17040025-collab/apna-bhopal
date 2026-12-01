package com.apnabhopal.notification.resilience;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Small circuit breaker:
 * CLOSED -> (N failures in a row) -> OPEN -> (wait) -> HALF_OPEN -> one trial call -> CLOSED or OPEN again.
 * While OPEN we fail fast instead of making users wait for a dead SMS provider.
 */
@Component
public class CircuitBreaker {

    public enum State { CLOSED, OPEN, HALF_OPEN }

    private static final Logger log = LoggerFactory.getLogger(CircuitBreaker.class);

    private final int failureThreshold;
    private final long openMillis;

    private State state = State.CLOSED;
    private int consecutiveFailures = 0;
    private long openedAt = 0;
    private boolean trialInFlight = false;

    public CircuitBreaker(@Value("${app.circuit.failure-threshold:5}") int failureThreshold,
                          @Value("${app.circuit.open-seconds:30}") long openSeconds) {
        this.failureThreshold = Math.max(1, failureThreshold);
        this.openMillis = Duration.ofSeconds(Math.max(1, openSeconds)).toMillis();
    }

    /** True if a call may go to the provider right now. */
    public synchronized boolean tryPass() {
        if (state == State.OPEN && System.currentTimeMillis() - openedAt >= openMillis) {
            state = State.HALF_OPEN;
            trialInFlight = false;
        }
        if (state == State.CLOSED) {
            return true;
        }
        if (state == State.HALF_OPEN && !trialInFlight) {
            trialInFlight = true;
            return true;
        }
        return false;
    }

    public synchronized void onSuccess() {
        if (state != State.CLOSED) {
            log.info("Circuit breaker CLOSED (provider theek ho gaya)");
        }
        state = State.CLOSED;
        consecutiveFailures = 0;
        trialInFlight = false;
    }

    public synchronized void onFailure() {
        consecutiveFailures++;
        trialInFlight = false;
        if (state == State.HALF_OPEN || consecutiveFailures >= failureThreshold) {
            state = State.OPEN;
            openedAt = System.currentTimeMillis();
            log.warn("Circuit breaker OPEN: {} failures, {} ms tak calls band", consecutiveFailures, openMillis);
        }
    }

    public synchronized State state() {
        return state;
    }

    public synchronized long secondsUntilRetry() {
        if (state != State.OPEN) {
            return 0;
        }
        long left = openMillis - (System.currentTimeMillis() - openedAt);
        return Math.max(1, (left + 999) / 1000);
    }
}
