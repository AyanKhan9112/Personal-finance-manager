package com.pfm.web;

import com.pfm.dao.BudgetDao;
import com.pfm.dao.Database;
import com.pfm.dao.ExpenseDao;
import com.pfm.dao.GoalDao;
import com.pfm.dao.SystemDao;
import com.pfm.dao.UserDao;
import com.pfm.service.AuditLogger;
import com.pfm.service.FinanceService;
import com.pfm.service.ReportService;
import com.pfm.service.UserService;

/** Creates the object graph once and shares it with the servlets. */
public class App implements AutoCloseable {
    final SystemDao system;
    final AuditLogger audit;
    public final UserService users;
    public final FinanceService finance;
    final ReportService reports = new ReportService();

    public App(String databaseFile) {
        Database db = new Database(databaseFile);
        system = new SystemDao(db);
        audit = new AuditLogger(system);
        users = new UserService(new UserDao(db), system, audit);
        finance = new FinanceService(new ExpenseDao(db), new BudgetDao(db), new GoalDao(db));
    }

    @Override
    public void close() {
        reports.close();
        audit.close();
    }
}
