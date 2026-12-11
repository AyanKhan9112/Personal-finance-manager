package com.pfm.model;

import java.time.LocalDate;

/** Amounts are stored in paise to avoid floating point rounding errors. */
public record Expense(int id, int userId, String title, long paise, Category category,
                      PaymentMethod method, LocalDate date, String notes) implements Owned {
}
