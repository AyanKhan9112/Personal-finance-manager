package com.pfm.model;

import java.time.LocalDate;

/** Spending limit for one category between two dates (both included). */
public record Budget(int id, int userId, Category category, long limitPaise,
                     LocalDate start, LocalDate end) implements Owned {

    public boolean covers(Expense expense) {
        return expense.category() == category
                && !expense.date().isBefore(start)
                && !expense.date().isAfter(end);
    }
}
