package com.pfm.web;

import com.pfm.exception.NotFoundException;
import com.pfm.exception.ValidationException;
import com.pfm.model.User;
import com.pfm.view.Html;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Common request handling: parameter parsing, flash messages and error handling. */
public abstract class BaseServlet extends HttpServlet {
    protected final transient App app;

    protected BaseServlet(App app) {
        this.app = app;
    }

    /** Renders the page body for a GET request. */
    protected abstract void show(HttpServletRequest request, HttpServletResponse response) throws IOException;

    /** Handles a form post and returns the path to redirect to. */
    protected String submit(HttpServletRequest request) {
        throw new NotFoundException("Action");
    }

    @Override
    protected final void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            show(request, response);
        } catch (NotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (ValidationException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    protected final void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String target;
        try {
            target = submit(request);
        } catch (ValidationException | NotFoundException e) {
            request.getSession().setAttribute("flash", e.getMessage());
            target = request.getServletPath();
        }
        response.sendRedirect(request.getContextPath() + target);
    }

    protected void render(HttpServletRequest request, HttpServletResponse response, String title, String body)
            throws IOException {
        String flash = (String) request.getSession().getAttribute("flash");
        request.getSession().removeAttribute("flash");
        response.setContentType("text/html");
        response.getWriter().write(Html.page(title, user(request), token(request), flash, body));
    }

    protected static User user(HttpServletRequest request) {
        return (User) request.getAttribute("user");
    }

    protected static String token(HttpServletRequest request) {
        return (String) request.getSession().getAttribute("csrf");
    }

    protected static String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    protected static int number(HttpServletRequest request, String name) {
        String value = param(request, name);
        try {
            return value.isEmpty() ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid number: " + name);
        }
    }

    protected static LocalDate date(HttpServletRequest request, String name) {
        try {
            return LocalDate.parse(param(request, name));
        } catch (DateTimeParseException e) {
            throw new ValidationException("Choose a valid date");
        }
    }

    protected static <E extends Enum<E>> E choice(Class<E> type, String value) {
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid selection");
        }
    }
}
