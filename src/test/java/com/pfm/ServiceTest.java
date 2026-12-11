package com.pfm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pfm.exception.NotFoundException;
import com.pfm.exception.ValidationException;
import com.pfm.model.Budget;
import com.pfm.model.Category;
import com.pfm.model.Expense;
import com.pfm.model.Goal;
import com.pfm.model.PaymentMethod;
import com.pfm.model.User;
import com.pfm.service.CsvExporter;
import com.pfm.service.Report;
import com.pfm.service.ReportService;
import com.pfm.util.Money;
import com.pfm.util.PasswordHasher;
import com.pfm.web.App;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ServiceTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 10);

    @TempDir
    Path folder;
    private App app;
    private User asha;
    private User ravi;

    @BeforeEach
    void setUp() {
        app = new App(folder.resolve("test.db").toString());
        app.users.register("Asha", "asha@example.com", "password123");
        app.users.register("Ravi", "ravi@example.com", "password123");
        asha = app.users.login("asha@example.com", "password123");
        ravi = app.users.login("ravi@example.com", "password123");
    }

    @AfterEach
    void tearDown() {
        app.close();
    }

    private Expense expense(User owner, long paise) {
        return new Expense(0, owner.id(), "Lunch", paise, Category.FOOD, PaymentMethod.UPI, DAY, "");
    }

    @Test
    void passwordsAreSaltedAndVerified() {
        String first = PasswordHasher.hash("secret-pass");
        assertTrue(PasswordHasher.matches("secret-pass", first));
        assertFalse(PasswordHasher.matches("other-pass", first));
        assertFalse(first.equals(PasswordHasher.hash("secret-pass")));
    }

    @Test
    void moneyRejectsBadInput() {
        assertEquals(1050, Money.parse("10.50"));
        for (String bad : List.of("0", "-5", "abc", "1.005", "")) {
            assertThrows(ValidationException.class, () -> Money.parse(bad));
        }
    }

    @Test
    void duplicateEmailAndRepeatedFailuresAreBlocked() {
        assertThrows(ValidationException.class,
                () -> app.users.register("X", "ASHA@example.com", "password123"));
        for (int i = 0; i < 5; i++) {
            assertThrows(ValidationException.class, () -> app.users.login("asha@example.com", "wrong"));
        }
        assertThrows(ValidationException.class, () -> app.users.login("asha@example.com", "password123"));
    }

    @Test
    void usersCannotTouchEachOthersData() {
        app.finance.save(expense(asha, 500));
        int id = app.finance.expenses(asha.id()).get(0).id();
        assertTrue(app.finance.expenses(ravi.id()).isEmpty());
        assertThrows(NotFoundException.class, () -> app.finance.expense(id, ravi.id()));
        assertThrows(NotFoundException.class, () -> app.finance.deleteExpense(id, ravi.id()));
    }

    @Test
    void regularUserCannotUseAdminActions() {
        assertThrows(ValidationException.class, () -> app.users.setActive(asha, ravi.id(), false));
    }

    @Test
    void concurrentContributionsAreNotLost() throws Exception {
        app.finance.save(new Goal(0, asha.id(), "Laptop", 100_000, 0, DAY.plusMonths(5)));
        int id = app.finance.goals(asha.id()).get(0).id();
        ExecutorService threads = Executors.newFixedThreadPool(8);
        List<Future<?>> jobs = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            jobs.add(threads.submit(() -> app.finance.contribute(id, asha.id(), 100)));
        }
        for (Future<?> job : jobs) {
            job.get();
        }
        threads.shutdown();
        assertEquals(4000, app.finance.goal(id, asha.id()).savedPaise());
        assertEquals(40, app.finance.history(id, asha.id()).size());
    }

    @Test
    void reportComputesTotalsBudgetLevelsAndForecast() {
        Budget budget = new Budget(1, asha.id(), Category.FOOD, 1000, DAY.withDayOfMonth(1), DAY.plusDays(5));
        try (ReportService reports = new ReportService()) {
            Report report = reports.build(List.of(expense(asha, 900)), List.of(budget), 80, DAY);
            assertEquals(900, report.totalPaise());
            assertEquals(2790, report.forecastPaise()); // 900 in 10 of 31 days
            assertEquals(Report.Level.WARNING, report.budgets().get(0).level());
        }
    }

    @Test
    void csvNeutralisesSpreadsheetFormulas() {
        Expense bad = new Expense(1, 1, "=1+1", 100, Category.OTHER, PaymentMethod.CASH, DAY, "");
        assertTrue(new CsvExporter().export(List.of(bad)).contains("\"'=1+1\""));
    }
}
