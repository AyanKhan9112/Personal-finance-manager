package com.pfm.service;

import com.pfm.model.Budget;
import com.pfm.model.Category;
import com.pfm.model.Expense;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/** Computes the independent parts of a report in parallel on a fixed thread pool. */
public class ReportService implements AutoCloseable {
    private final ExecutorService pool = Executors.newFixedThreadPool(4);

    public Report build(List<Expense> expenses, List<Budget> budgets, int warningPercent, LocalDate today) {
        List<Expense> snapshot = List.copyOf(expenses); // immutable, safe to share between threads

        CompletableFuture<Map<Category, Long>> byCategory =
                CompletableFuture.supplyAsync(() -> byCategory(snapshot), pool);
        CompletableFuture<Map<YearMonth, Long>> byMonth =
                CompletableFuture.supplyAsync(() -> byMonth(snapshot), pool);
        CompletableFuture<List<Report.BudgetUsage>> usage = CompletableFuture.supplyAsync(
                () -> budgets.stream().map(b -> usage(b, snapshot, warningPercent)).toList(), pool);

        long total = snapshot.stream().mapToLong(Expense::paise).sum();
        long month = byMonth.join().getOrDefault(YearMonth.from(today), 0L);
        return new Report(total, month, forecast(month, today),
                byCategory.join(), byMonth.join(), usage.join());
    }

    /** Straight line projection of this month's spending to the end of the month. */
    static long forecast(long monthSoFar, LocalDate today) {
        return monthSoFar * today.lengthOfMonth() / today.getDayOfMonth();
    }

    private static Map<Category, Long> byCategory(List<Expense> expenses) {
        return expenses.stream().collect(Collectors.groupingBy(Expense::category,
                () -> new EnumMap<>(Category.class), Collectors.summingLong(Expense::paise)));
    }

    private static Map<YearMonth, Long> byMonth(List<Expense> expenses) {
        return expenses.stream().collect(Collectors.groupingBy(e -> YearMonth.from(e.date()),
                TreeMap::new, Collectors.summingLong(Expense::paise)));
    }

    private static Report.BudgetUsage usage(Budget budget, List<Expense> expenses, int warningPercent) {
        long spent = expenses.stream().filter(budget::covers).mapToLong(Expense::paise).sum();
        int percent = (int) Math.min(999, spent * 100 / budget.limitPaise());
        Report.Level level = spent > budget.limitPaise() ? Report.Level.EXCEEDED
                : percent >= warningPercent ? Report.Level.WARNING : Report.Level.OK;
        return new Report.BudgetUsage(budget, spent, percent, level);
    }

    @Override
    public void close() {
        pool.shutdown();
    }
}
