package com.pfm.web;

import com.pfm.view.AccountViews;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ProfileServlet extends BaseServlet {
    public ProfileServlet(App app) {
        super(app);
    }

    @Override
    protected void show(HttpServletRequest request, HttpServletResponse response) throws IOException {
        render(request, response, "Profile", AccountViews.profile(user(request), token(request)));
    }

    @Override
    protected String submit(HttpServletRequest request) {
        if ("password".equals(param(request, "action"))) {
            String current = request.getParameter("current");
            app.users.changePassword(user(request), current == null ? "" : current,
                    request.getParameter("next"));
        } else {
            app.users.rename(user(request), param(request, "name"));
        }
        request.getSession().setAttribute("flash", "Saved");
        return "/profile";
    }
}
