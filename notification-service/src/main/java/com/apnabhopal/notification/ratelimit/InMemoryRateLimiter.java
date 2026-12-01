package com.apnabhopal.notification.ratelimit;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InMemoryRateLimiter implements RateLimiter {

    private static final long MAX_WINDOW_MS = Duration.ofHours(1).toMillis();

    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    @Override
    public Decision tryAcquire(String key, int limit, Duration window) {
        long now = System.currentTimeMillis();
        long windowMs = window.toMillis();
        Deque<Long> q = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty() && now - q.peekFirst() >= windowMs) {
                q.pollFirst();
            }
            if (q.size() >= limit) {
                long retryAfterMs = windowMs - (now - q.peekFirst());
                return new Decision(false, Math.max(1, (retryAfterMs + 999) / 1000));
            }
            q.addLast(now);
            return Decision.allow();
        }
    }

    /** Drops old entries every 10 minutes so memory does not grow forever. */
    @Scheduled(fixedDelay = 600_000)
    public void cleanup() {
        long now = System.currentTimeMillis();
        hits.entrySet().removeIf(e -> {
            Deque<Long> q = e.getValue();
            synchronized (q) {
                while (!q.isEmpty() && now - q.peekFirst() >= MAX_WINDOW_MS) {
                    q.pollFirst();
                }
                return q.isEmpty();
            }
        });
    }
}
