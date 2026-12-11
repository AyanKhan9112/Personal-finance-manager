package com.pfm.web;

import com.pfm.model.User;
import com.pfm.view.Html;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;

/**
 * Runs before every servlet: encoding, security headers, CSRF check, login,
 * disabled accounts, maintenance mode and the admin area.
 */
public class SecurityFilter extends HttpFilter {
    private static final Set<String> PUBLIC = Set.of("/login", "/register");

    private final transient App app;

    public SecurityFilter(App app) {
        this.app = app;
    }

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Content-Security-Policy", "default-src 'self'; style-src 'unsafe-inline'");
        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession();
        String token = (String) session.getAttribute("csrf");
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute("csrf", token);
        }
        if ("POST".equals(request.getMethod()) && !token.equals(request.getParameter("csrf"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Form expired, reload the page");
            return;
        }

        String path = request.getServletPath();
        // Reload on every request so that disabling or demoting an account works at once.
        Integer id = (Integer) session.getAttribute("userId");
        User user = id == null ? null : app.users.find(id).filter(User::active).orElse(null);

        if (user == null) {
            if (PUBLIC.contains(path)) {
                chain.doFilter(request, response);
            } else {
                session.removeAttribute("userId");
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return;
        }
        request.setAttribute("user", user);

        if (!user.canAccessAdmin() && !"/logout".equals(path) && app.system.settings().maintenance()) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType("text/html");
            response.getWriter().write(Html.page("Maintenance", user, token, null,
                    "<p>The application is under maintenance. Please try again later.</p>"));
            return;
        }
        if (path.startsWith("/admin") && !user.canAccessAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }
}
