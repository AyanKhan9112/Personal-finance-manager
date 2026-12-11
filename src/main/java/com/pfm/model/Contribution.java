package com.pfm.model;

import java.time.LocalDate;

public record Contribution(int id, int goalId, long paise, LocalDate date) {
}
