package com.pfm.util;

import com.pfm.exception.ValidationException;
import java.math.BigDecimal;

/** Conversion between rupee text and paise. */
public final class Money {
    private static final long MAX_PAISE = 100_000_000_000L; // 100 crore rupees

    private Money() {
    }

    public static long parse(String text) {
        try {
            long paise = new BigDecimal(text.trim()).movePointRight(2).longValueExact();
            if (paise <= 0 || paise > MAX_PAISE) {
                throw new ValidationException("Amount must be between 0.01 and 100 crore");
            }
            return paise;
        } catch (NumberFormatException | ArithmeticException e) {
            throw new ValidationException("Enter a valid amount with at most 2 decimals");
        }
    }

    public static String plain(long paise) {
        return BigDecimal.valueOf(paise, 2).toPlainString();
    }

    public static String format(long paise) {
        return "₹" + plain(paise);
    }
}
