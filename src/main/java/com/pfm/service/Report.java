package com.pfm.service;

import com.pfm.model.Budget;
import com.pfm.model.Category;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/** Everything the dashboard and the report page show. */
public record Report(long totalPaise, long monthPaise, long forecastPaise,
                     Map<Category, Long> byCategory, Map<YearMonth, Long> byMonth,
                     List<BudgetUsage> budgets) {

    public enum Level { OK, WARNING, EXCEEDED }

    public record BudgetUsage(Budget budget, long spentPaise, int percent, Level level) {
    }
}
