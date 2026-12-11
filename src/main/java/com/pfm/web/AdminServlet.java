package com.pfm.web;

import com.pfm.model.Role;
import com.pfm.model.Settings;
import com.pfm.view.AccountViews;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class AdminServlet extends BaseServlet {
    public AdminServlet(App app) {
        super(app);
    }

    @Override
    protected void show(HttpServletRequest request, HttpServletResponse response) throws IOException {
        render(request, response, "Admin", AccountViews.admin(app.users.all(), app.system.settings(),
                app.system.recentAudit(30), user(request).id(), token(request)));
    }

    @Override
    protected String submit(HttpServletRequest request) {
        int id = number(request, "id");
        switch (param(request, "action")) {
            case "enable" -> app.users.setActive(user(request), id, true);
            case "disable" -> app.users.setActive(user(request), id, false);
            case "promote" -> app.users.setRole(user(request), id, Role.ADMIN);
            case "demote" -> app.users.setRole(user(request), id, Role.USER);
            case "delete" -> app.users.delete(user(request), id);
            case "settings" -> app.users.saveSettings(user(request), new Settings(
                    request.getParameter("registrationOpen") != null,
                    request.getParameter("maintenance") != null,
                    number(request, "warningPercent")));
            default -> {
                // unknown action: nothing to change
            }
        }
        return "/admin";
    }
}
