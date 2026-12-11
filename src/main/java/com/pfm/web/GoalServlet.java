package com.pfm.web;

import com.pfm.model.Goal;
import com.pfm.util.Money;
import com.pfm.view.FinanceViews;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class GoalServlet extends BaseServlet {
    public GoalServlet(App app) {
        super(app);
    }

    @Override
    protected void show(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int userId = user(request).id();
        int editId = number(request, "edit");
        int historyId = number(request, "history");
        Goal editing = editId == 0 ? null : app.finance.goal(editId, userId);
        render(request, response, "Savings goals", FinanceViews.goals(app.finance.goals(userId), editing,
                historyId == 0 ? null : app.finance.history(historyId, userId), token(request)));
    }

    @Override
    protected String submit(HttpServletRequest request) {
        int userId = user(request).id();
        int id = number(request, "id");
        switch (param(request, "action")) {
            case "delete" -> app.finance.deleteGoal(id, userId);
            case "contribute" -> app.finance.contribute(id, userId, Money.parse(param(request, "amount")));
            default -> app.finance.save(new Goal(id, userId, param(request, "title"),
                    Money.parse(param(request, "target")), 0, date(request, "deadline")));
        }
        return "/goals";
    }
}
