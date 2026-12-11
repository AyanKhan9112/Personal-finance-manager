package com.pfm.web;

import com.pfm.model.Category;
import com.pfm.model.Expense;
import com.pfm.model.PaymentMethod;
import com.pfm.util.Money;
import com.pfm.view.FinanceViews;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ExpenseServlet extends BaseServlet {
    public ExpenseServlet(App app) {
        super(app);
    }

    @Override
    protected void show(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int userId = user(request).id();
        String text = param(request, "q");
        String filter = param(request, "category");
        Category category = filter.isEmpty() ? null : choice(Category.class, filter);
        int editId = number(request, "edit");
        Expense editing = editId == 0 ? null : app.finance.expense(editId, userId);
        render(request, response, "Expenses", FinanceViews.expenses(
                app.finance.search(userId, text, category), editing, text, category, token(request)));
    }

    @Override
    protected String submit(HttpServletRequest request) {
        int userId = user(request).id();
        if ("delete".equals(param(request, "action"))) {
            app.finance.deleteExpense(number(request, "id"), userId);
        } else {
            app.finance.save(new Expense(number(request, "id"), userId, param(request, "title"),
                    Money.parse(param(request, "amount")),
                    choice(Category.class, param(request, "category")),
                    choice(PaymentMethod.class, param(request, "method")),
                    date(request, "date"), param(request, "notes")));
        }
        return "/expenses";
    }
}
