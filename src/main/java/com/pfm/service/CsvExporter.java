package com.pfm.service;

import com.pfm.model.Expense;
import com.pfm.util.Money;
import java.util.List;

public class CsvExporter implements ReportExporter {
    @Override
    public String contentType() {
        return "text/csv";
    }

    @Override
    public String fileName() {
        return "expenses.csv";
    }

    @Override
    public String export(List<Expense> expenses) {
        StringBuilder out = new StringBuilder("Date,Title,Category,Method,Amount\r\n");
        for (Expense e : expenses) {
            out.append(e.date()).append(',').append(cell(e.title())).append(',')
                    .append(cell(e.category().label())).append(',').append(cell(e.method().label()))
                    .append(',').append(Money.plain(e.paise())).append("\r\n");
        }
        return out.toString();
    }

    /** Quotes the value and stops spreadsheet programs from running it as a formula. */
    static String cell(String value) {
        String safe = value.matches("(?s)^[=+\\-@\t\r].*") ? "'" + value : value;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
