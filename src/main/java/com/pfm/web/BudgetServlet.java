package com.pfm.web;

import com.pfm.model.Budget;
import com.pfm.model.Category;
import com.pfm.service.Report;
import com.pfm.util.Money;
import com.pfm.view.FinanceViews;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

public class BudgetServlet extends BaseServlet {
    public BudgetServlet(App app) {
        super(app);
    }

    @Override
    protected void show(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int userId = user(request).id();
        int editId = number(request, "edit");
        Budget editing = editId == 0 ? null : app.finance.budget(editId, userId);
        Report report = app.reports.build(app.finance.expenses(userId), app.finance.budgets(userId),
                app.system.settings().warningPercent(), LocalDate.now());
        render(request, response, "Budgets",
                FinanceViews.budgets(report.budgets(), editing, token(request)));
    }

    @Override
    protected String submit(HttpServletRequest request) {
        int userId = user(request).id();
        if ("delete".equals(param(request, "action"))) {
            app.finance.deleteBudget(number(request, "id"), userId);
        } else {
            app.finance.save(new Budget(number(request, "id"), userId,
                    choice(Category.class, param(request, "category")),
                    Money.parse(param(request, "amount")),
                    date(request, "start"), date(request, "end")));
        }
        return "/budgets";
    }
}
