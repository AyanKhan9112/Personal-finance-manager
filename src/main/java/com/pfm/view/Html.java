package com.pfm.view;

import com.pfm.model.User;
import java.util.List;

/** Small helpers for safe HTML. All user data must pass through {@link #esc}. */
public final class Html {
    private static final String CSS = """
            body{font-family:system-ui,sans-serif;margin:0;background:#f4f6f8;color:#1c2430}
            nav{background:#0f5f4a;padding:12px 24px;display:flex;gap:18px;align-items:center;flex-wrap:wrap}
            nav a{color:#fff;text-decoration:none}nav form{margin:0 0 0 auto}
            main{max-width:960px;margin:24px auto;padding:0 16px}
            section{background:#fff;border-radius:10px;padding:18px;margin-bottom:18px;overflow-x:auto}
            table{width:100%;border-collapse:collapse}td,th{text-align:left;padding:8px;border-bottom:1px solid #e3e7ec}
            input,select{padding:8px;border:1px solid #c6ced8;border-radius:6px;margin:4px 8px 4px 0}
            button{padding:8px 14px;border:0;border-radius:6px;background:#0f8f6c;color:#fff;cursor:pointer}
            .inline{display:inline}.flash{background:#fff3cd;padding:12px;border-radius:8px}
            .cards{display:flex;gap:18px;flex-wrap:wrap}.cards section{flex:1;min-width:200px}
            .big{font-size:1.6rem;font-weight:700}progress{width:160px}
            .WARNING{color:#b26a00;font-weight:700}.EXCEEDED{color:#b3261e;font-weight:700}
            """;

    private Html() {
    }

    public static String esc(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    public static String page(String title, User user, String token, String flash, String body) {
        StringBuilder nav = new StringBuilder("<nav><strong><a href=\"/dashboard\">Finance Manager</a></strong>");
        if (user != null) {
            for (String item : List.of("expenses", "budgets", "goals", "reports", "profile")) {
                nav.append("<a href=\"/").append(item).append("\">")
                        .append(Character.toUpperCase(item.charAt(0))).append(item.substring(1)).append("</a>");
            }
            if (user.canAccessAdmin()) {
                nav.append("<a href=\"/admin\">Admin</a>");
            }
            nav.append(form("/logout", token, "<button>Sign out</button>"));
        }
        return "<!doctype html><html lang=\"en\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                + "<title>" + esc(title) + "</title><style>" + CSS + "</style></head><body>"
                + nav.append("</nav><main><h1>") + esc(title) + "</h1>"
                + (flash == null ? "" : "<p class=\"flash\">" + esc(flash) + "</p>")
                + body + "</main></body></html>";
    }

    /** A POST form that always carries the CSRF token. */
    public static String form(String action, String token, String content) {
        return "<form class=\"inline\" method=\"post\" action=\"" + action + "\">"
                + hidden("csrf", token) + content + "</form>";
    }

    public static String hidden(String name, Object value) {
        return "<input type=\"hidden\" name=\"" + name + "\" value=\"" + esc(String.valueOf(value)) + "\">";
    }

    public static String input(String type, String name, String label, Object value) {
        String extra = "number".equals(type) ? " step=\"0.01\" min=\"0.01\"" : "";
        return "<label>" + label + " <input type=\"" + type + "\" name=\"" + name + "\" value=\""
                + esc(value == null ? "" : value.toString()) + "\"" + extra + " required></label>";
    }

    public static String button(String action, String token, int id, String verb, String label) {
        return form(action, token, hidden("id", id) + hidden("action", verb) + "<button>" + label + "</button>");
    }

    public static String section(String heading, String content) {
        return "<section><h2>" + heading + "</h2>" + content + "</section>";
    }

    public static String table(List<String> headings, List<String> rows) {
        if (rows.isEmpty()) {
            return "<p>Nothing here yet.</p>";
        }
        return "<table><tr><th>" + String.join("</th><th>", headings) + "</th></tr>"
                + String.join("", rows) + "</table>";
    }

    /** Cells must already be escaped. */
    public static String row(String... cells) {
        return "<tr><td>" + String.join("</td><td>", cells) + "</td></tr>";
    }
}
