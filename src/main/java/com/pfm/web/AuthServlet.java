package com.pfm.web;

import com.pfm.exception.ValidationException;
import com.pfm.model.User;
import com.pfm.view.AccountViews;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Handles /login, /register and /logout. */
public class AuthServlet extends BaseServlet {
    public AuthServlet(App app) {
        super(app);
    }

    @Override
    protected void show(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (user(request) != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else if ("/register".equals(request.getServletPath())) {
            render(request, response, "Create account", AccountViews.register(token(request)));
        } else {
            render(request, response, "Sign in", AccountViews.login(token(request)));
        }
    }

    @Override
    protected String submit(HttpServletRequest request) {
        HttpSession session = request.getSession();
        switch (request.getServletPath()) {
            case "/register" -> {
                app.users.register(param(request, "name"), param(request, "email"),
                        request.getParameter("password"));
                session.setAttribute("flash", "Account created. Sign in now.");
                return "/login";
            }
            case "/login" -> {
                String password = request.getParameter("password");
                if (password == null) {
                    throw new ValidationException("Enter your password");
                }
                User user = app.users.login(param(request, "email"), password);
                request.changeSessionId(); // prevents session fixation
                session.setAttribute("userId", user.id());
                return "/dashboard";
            }
            default -> {
                session.invalidate();
                return "/login";
            }
        }
    }
}
