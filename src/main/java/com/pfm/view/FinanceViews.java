package com.pfm.view;

import static com.pfm.view.Html.button;
import static com.pfm.view.Html.esc;
import static com.pfm.view.Html.form;
import static com.pfm.view.Html.hidden;
import static com.pfm.view.Html.input;
import static com.pfm.view.Html.row;
import static com.pfm.view.Html.section;
import static com.pfm.view.Html.table;

import com.pfm.model.Budget;
import com.pfm.model.Category;
import com.pfm.model.Contribution;
import com.pfm.model.Expense;
import com.pfm.model.Goal;
import com.pfm.model.PaymentMethod;
import com.pfm.service.Report;
import com.pfm.util.Money;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

/** Pages for dashboard, expenses, budgets, goals and reports. */
public final class FinanceViews {
    private FinanceViews() {
    }

    public static String dashboard(Report report, List<Goal> goals) {
        List<String> alerts = report.budgets().stream()
                .filter(u -> u.level() != Report.Level.OK)
                .map(u -> "<li class=\"" + u.level() + "\">" + esc(u.budget().category().label())
                        + ": " + u.percent() + "% used</li>")
                .toList();
        return "<div class=\"cards\">"
                + card("Spent this month", report.monthPaise())
                + card("Month-end forecast", report.forecastPaise())
                + card("Total spent", report.totalPaise())
                + "</div>"
                + section("Budget alerts", alerts.isEmpty() ? "<p>All budgets are on track.</p>"
                        : "<ul>" + String.join("", alerts) + "</ul>")
                + section("Goals", table(List.of("Goal", "Progress", "Save per month"),
                        goals.stream().map(g -> row(esc(g.title()), progress(g.percent()),
                                Money.format(g.monthlyNeeded(LocalDate.now())))).toList()));
    }

    public static String expenses(List<Expense> list, Expense editing, String text, Category filter,
                                  String token) {
        Expense e = editing;
        String fields = hidden("id", e == null ? 0 : e.id())
                + input("text", "title", "Title", e == null ? "" : e.title())
                + input("number", "amount", "Amount", e == null ? "" : Money.plain(e.paise()))
                + select("category", Category.values(), e == null ? null : e.category(), Category::label)
                + select("method", PaymentMethod.values(), e == null ? null : e.method(), PaymentMethod::label)
                + input("date", "date", "Date", e == null ? LocalDate.now() : e.date())
                + "<input name=\"notes\" placeholder=\"Notes (optional)\" value=\""
                + esc(e == null ? "" : e.notes()) + "\"><button>Save</button>";

        StringBuilder search = new StringBuilder("<form method=\"get\" action=\"/expenses\">"
                + "<input name=\"q\" placeholder=\"Search\" value=\"" + esc(text) + "\">"
                + "<select name=\"category\"><option value=\"\">All categories</option>");
        for (Category c : Category.values()) {
            search.append("<option value=\"").append(c.name()).append('"')
                    .append(c == filter ? " selected" : "").append('>').append(esc(c.label())).append("</option>");
        }
        search.append("</select><button>Filter</button></form>");

        return section(e == null ? "Add expense" : "Edit expense", form("/expenses", token, fields))
                + section("History", search + table(
                        List.of("Date", "Title", "Category", "Method", "Amount", ""),
                        list.stream().map(x -> row(x.date().toString(), esc(x.title()),
                                esc(x.category().label()), esc(x.method().label()), Money.format(x.paise()),
                                "<a href=\"/expenses?edit=" + x.id() + "\">Edit</a> "
                                        + button("/expenses", token, x.id(), "delete", "Delete"))).toList()));
    }

    public static String budgets(List<Report.BudgetUsage> list, Budget editing, String token) {
        Budget b = editing;
        LocalDate today = LocalDate.now();
        String fields = hidden("id", b == null ? 0 : b.id())
                + select("category", Category.values(), b == null ? null : b.category(), Category::label)
                + input("number", "amount", "Limit", b == null ? "" : Money.plain(b.limitPaise()))
                + input("date", "start", "From", b == null ? today.withDayOfMonth(1) : b.start())
                + input("date", "end", "To", b == null ? today.withDayOfMonth(today.lengthOfMonth()) : b.end())
                + "<button>Save</button>";
        return section(b == null ? "Add budget" : "Edit budget", form("/budgets", token, fields))
                + section("Your budgets", table(
                        List.of("Category", "Period", "Spent / Limit", "Used", ""),
                        list.stream().map(u -> row(esc(u.budget().category().label()),
                                u.budget().start() + " to " + u.budget().end(),
                                Money.format(u.spentPaise()) + " / " + Money.format(u.budget().limitPaise()),
                                "<span class=\"" + u.level() + "\">" + u.percent() + "% " + u.level() + "</span>",
                                "<a href=\"/budgets?edit=" + u.budget().id() + "\">Edit</a> "
                                        + button("/budgets", token, u.budget().id(), "delete", "Delete")))
                                .toList()));
    }

    public static String goals(List<Goal> list, Goal editing, List<Contribution> history, String token) {
        Goal g = editing;
        String fields = hidden("id", g == null ? 0 : g.id())
                + input("text", "title", "Goal", g == null ? "" : g.title())
                + input("number", "target", "Target", g == null ? "" : Money.plain(g.targetPaise()))
                + input("date", "deadline", "Deadline", g == null ? LocalDate.now().plusMonths(6) : g.deadline())
                + "<button>Save</button>";
        String html = section(g == null ? "New goal" : "Edit goal", form("/goals", token, fields))
                + section("Your goals", table(
                        List.of("Goal", "Saved / Target", "Progress", "Deadline", "Add money", ""),
                        list.stream().map(x -> row(esc(x.title()),
                                Money.format(x.savedPaise()) + " / " + Money.format(x.targetPaise()),
                                progress(x.percent()) + (x.completed() ? " Completed" : ""),
                                x.deadline().toString(),
                                form("/goals", token, hidden("id", x.id()) + hidden("action", "contribute")
                                        + input("number", "amount", "", "") + "<button>Add</button>"),
                                "<a href=\"/goals?edit=" + x.id() + "\">Edit</a> "
                                        + "<a href=\"/goals?history=" + x.id() + "\">History</a> "
                                        + button("/goals", token, x.id(), "delete", "Delete"))).toList()));
        if (history != null) {
            html += section("Contribution history", table(List.of("Date", "Amount"),
                    history.stream().map(c -> row(c.date().toString(), Money.format(c.paise()))).toList()));
        }
        return html;
    }

    public static String reports(Report report) {
        return section("By category", table(List.of("Category", "Spent", "Share"),
                report.byCategory().entrySet().stream().map(e -> row(esc(e.getKey().label()),
                        Money.format(e.getValue()),
                        progress((int) (e.getValue() * 100 / report.totalPaise())))).toList()))
                + section("By month", table(List.of("Month", "Spent"),
                report.byMonth().entrySet().stream()
                        .map(e -> row(e.getKey().toString(), Money.format(e.getValue()))).toList()))
                + section("Download", "<a href=\"/reports?format=csv\">CSV</a> | "
                + "<a href=\"/reports?format=txt\">Text statement</a>");
    }

    private static String card(String label, long paise) {
        return "<section><div>" + label + "</div><div class=\"big\">" + Money.format(paise) + "</div></section>";
    }

    private static String progress(int percent) {
        return "<progress max=\"100\" value=\"" + percent + "\"></progress> " + percent + "%";
    }

    private static <E extends Enum<E>> String select(String name, E[] values, E selected,
                                                     Function<E, String> label) {
        StringBuilder out = new StringBuilder("<select name=\"").append(name).append("\">");
        for (E value : values) {
            out.append("<option value=\"").append(value.name()).append('"')
                    .append(value == selected ? " selected" : "").append('>')
                    .append(esc(label.apply(value))).append("</option>");
        }
        return out.append("</select>").toString();
    }
}
