package com.pfm.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/** Blocks password guessing: 5 failures in 10 minutes lock the email. Thread safe. */
public class LoginLimiter {
    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(10);

    private final Map<String, Deque<Instant>> failures = new HashMap<>();
    private final Clock clock;

    public LoginLimiter(Clock clock) {
        this.clock = clock;
    }

    public synchronized boolean isLocked(String email) {
        Deque<Instant> times = failures.get(email);
        if (times == null) {
            return false;
        }
        Instant oldest = clock.instant().minus(WINDOW);
        while (!times.isEmpty() && times.peekFirst().isBefore(oldest)) {
            times.removeFirst();
        }
        return times.size() >= MAX_FAILURES;
    }

    public synchronized void recordFailure(String email) {
        failures.computeIfAbsent(email, key -> new ArrayDeque<>()).addLast(clock.instant());
    }

    public synchronized void reset(String email) {
        failures.remove(email);
    }
}
