package com.pfm.service;

import com.pfm.dao.BudgetDao;
import com.pfm.dao.ExpenseDao;
import com.pfm.dao.GenericDao;
import com.pfm.dao.GoalDao;
import com.pfm.exception.NotFoundException;
import com.pfm.exception.ValidationException;
import com.pfm.model.Budget;
import com.pfm.model.Category;
import com.pfm.model.Contribution;
import com.pfm.model.Expense;
import com.pfm.model.Goal;
import com.pfm.model.Owned;
import java.time.LocalDate;
import java.util.List;

/** Business rules for expenses, budgets and savings goals. */
public class FinanceService {
    private final ExpenseDao expenses;
    private final BudgetDao budgets;
    private final GoalDao goals;

    public FinanceService(ExpenseDao expenses, BudgetDao budgets, GoalDao goals) {
        this.expenses = expenses;
        this.budgets = budgets;
        this.goals = goals;
    }

    // --- expenses ---

    public List<Expense> expenses(int userId) {
        return expenses.findAll(userId);
    }

    /** Filters by free text and category. A null category means all of them. */
    public List<Expense> search(int userId, String text, Category category) {
        String needle = text == null ? "" : text.trim().toLowerCase();
        return expenses(userId).stream()
                .filter(e -> category == null || e.category() == category)
                .filter(e -> needle.isEmpty() || e.title().toLowerCase().contains(needle)
                        || e.notes().toLowerCase().contains(needle))
                .toList();
    }

    public Expense expense(int id, int userId) {
        return require(expenses, id, userId, "Expense");
    }

    public void save(Expense expense) {
        Validator.text(expense.title(), "Title", 150);
        if (expense.notes().length() > 500) {
            throw new ValidationException("Notes can have at most 500 characters");
        }
        store(expenses, expense, "Expense");
    }

    public void deleteExpense(int id, int userId) {
        remove(expenses, id, userId, "Expense");
    }

    // --- budgets ---

    public List<Budget> budgets(int userId) {
        return budgets.findAll(userId);
    }

    public Budget budget(int id, int userId) {
        return require(budgets, id, userId, "Budget");
    }

    public void save(Budget budget) {
        if (budget.end().isBefore(budget.start())) {
            throw new ValidationException("End date cannot be before start date");
        }
        store(budgets, budget, "Budget");
    }

    public void deleteBudget(int id, int userId) {
        remove(budgets, id, userId, "Budget");
    }

    // --- goals ---

    public List<Goal> goals(int userId) {
        return goals.findAll(userId);
    }

    public Goal goal(int id, int userId) {
        return require(goals, id, userId, "Goal");
    }

    public void save(Goal goal) {
        Validator.text(goal.title(), "Title", 150);
        store(goals, goal, "Goal");
    }

    public void deleteGoal(int id, int userId) {
        remove(goals, id, userId, "Goal");
    }

    public void contribute(int goalId, int userId, long paise) {
        if (paise <= 0) {
            throw new ValidationException("Contribution must be positive");
        }
        goals.contribute(goalId, userId, paise, LocalDate.now());
    }

    public List<Contribution> history(int goalId, int userId) {
        return goals.history(goalId, userId);
    }

    // --- generic helpers shared by all three record types ---

    private static <T extends Owned> T require(GenericDao<T> dao, int id, int userId, String what) {
        return dao.findById(id, userId).orElseThrow(() -> new NotFoundException(what));
    }

    private static <T extends Owned> void store(GenericDao<T> dao, T item, String what) {
        if (item.id() == 0) {
            dao.insert(item);
        } else if (!dao.update(item)) {
            throw new NotFoundException(what);
        }
    }

    private static <T extends Owned> void remove(GenericDao<T> dao, int id, int userId, String what) {
        if (!dao.delete(id, userId)) {
            throw new NotFoundException(what);
        }
    }
}
