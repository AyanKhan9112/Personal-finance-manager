package com.pfm.service;

import com.pfm.model.Expense;
import com.pfm.util.Money;
import java.util.List;

public class TextExporter implements ReportExporter {
    @Override
    public String contentType() {
        return "text/plain";
    }

    @Override
    public String fileName() {
        return "expenses.txt";
    }

    @Override
    public String export(List<Expense> expenses) {
        StringBuilder out = new StringBuilder("EXPENSE STATEMENT\n\n");
        for (Expense e : expenses) {
            out.append(e.date()).append("  ").append(e.title()).append("  ")
                    .append(Money.format(e.paise())).append('\n');
        }
        long total = expenses.stream().mapToLong(Expense::paise).sum();
        return out.append("\nTotal: ").append(Money.format(total)).append('\n').toString();
    }
}
