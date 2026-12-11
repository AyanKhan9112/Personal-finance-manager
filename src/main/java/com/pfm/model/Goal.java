package com.pfm.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record Goal(int id, int userId, String title, long targetPaise, long savedPaise,
                   LocalDate deadline) implements Owned {

    public boolean completed() {
        return savedPaise >= targetPaise;
    }

    public int percent() {
        return (int) Math.min(100, savedPaise * 100 / targetPaise);
    }

    /** Amount to save each month from today to reach the target by the deadline. */
    public long monthlyNeeded(LocalDate today) {
        long remaining = Math.max(0, targetPaise - savedPaise);
        long months = Math.max(1, ChronoUnit.MONTHS.between(today, deadline));
        return (remaining + months - 1) / months;
    }
}
