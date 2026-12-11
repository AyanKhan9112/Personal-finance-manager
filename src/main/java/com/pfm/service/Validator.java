package com.pfm.service;

import com.pfm.exception.ValidationException;

/** Shared input checks. */
public final class Validator {
    private Validator() {
    }

    public static String text(String value, String field, int max) {
        String clean = value == null ? "" : value.trim();
        if (clean.isEmpty() || clean.length() > max) {
            throw new ValidationException(field + " is required (at most " + max + " characters)");
        }
        return clean;
    }
}
