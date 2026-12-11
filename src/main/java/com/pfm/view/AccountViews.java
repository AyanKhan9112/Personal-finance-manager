package com.pfm.view;

import static com.pfm.view.Html.button;
import static com.pfm.view.Html.esc;
import static com.pfm.view.Html.form;
import static com.pfm.view.Html.hidden;
import static com.pfm.view.Html.input;
import static com.pfm.view.Html.row;
import static com.pfm.view.Html.section;
import static com.pfm.view.Html.table;

import com.pfm.model.AuditEntry;
import com.pfm.model.Role;
import com.pfm.model.Settings;
import com.pfm.model.User;
import java.util.List;

/** Pages for sign in, registration, profile and administration. */
public final class AccountViews {
    private AccountViews() {
    }

    public static String login(String token) {
        return section("Welcome back", form("/login", token,
                input("email", "email", "Email", "") + input("password", "password", "Password", "")
                        + "<button>Sign in</button>") + "<p><a href=\"/register\">Create an account</a></p>");
    }

    public static String register(String token) {
        return section("New account", form("/register", token,
                input("text", "name", "Name", "") + input("email", "email", "Email", "")
                        + input("password", "password", "Password (8+ characters)", "")
                        + "<button>Register</button>") + "<p><a href=\"/login\">Back to sign in</a></p>");
    }

    public static String profile(User user, String token) {
        return section("Details", "<p>" + esc(user.email()) + " (" + user.role() + ")</p>"
                + form("/profile", token, input("text", "name", "Name", user.name()) + "<button>Save</button>"))
                + section("Change password", form("/profile", token, hidden("action", "password")
                + input("password", "current", "Current", "") + input("password", "next", "New", "")
                + "<button>Change</button>"));
    }

    public static String admin(List<User> users, Settings s, List<AuditEntry> log, int selfId, String token) {
        List<String> rows = users.stream().map(u -> row(esc(u.name()), esc(u.email()), u.role().name(),
                u.active() ? "Active" : "Disabled",
                u.id() == selfId ? "(you)"
                        : button("/admin", token, u.id(), u.active() ? "disable" : "enable",
                                u.active() ? "Disable" : "Enable") + " "
                        + button("/admin", token, u.id(), u.role() == Role.ADMIN ? "demote" : "promote",
                                u.role() == Role.ADMIN ? "Make user" : "Make admin") + " "
                        + button("/admin", token, u.id(), "delete", "Delete"))).toList();

        String settings = form("/admin", token, hidden("action", "settings")
                + checkbox("registrationOpen", "Registration open", s.registrationOpen())
                + checkbox("maintenance", "Maintenance mode", s.maintenance())
                + input("number", "warningPercent", "Budget warning %", s.warningPercent())
                        .replace("step=\"0.01\" min=\"0.01\"", "step=\"1\" min=\"1\" max=\"100\"")
                + "<button>Save settings</button>");

        return section("Users", table(List.of("Name", "Email", "Role", "Status", "Actions"), rows))
                + section("System settings", settings)
                + section("Recent activity", table(List.of("Time", "Actor", "Action"),
                log.stream().map(a -> row(esc(a.at()), esc(a.actor()), esc(a.action()))).toList()));
    }

    private static String checkbox(String name, String label, boolean checked) {
        return "<label><input type=\"checkbox\" name=\"" + name + "\"" + (checked ? " checked" : "")
                + "> " + label + "</label> ";
    }
}
