package com.pfm.web;

import com.pfm.service.CsvExporter;
import com.pfm.service.Report;
import com.pfm.service.ReportExporter;
import com.pfm.service.TextExporter;
import com.pfm.view.FinanceViews;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

/** Handles /dashboard, /reports and report downloads. */
public class ReportServlet extends BaseServlet {
    private static final Map<String, ReportExporter> EXPORTERS =
            Map.of("csv", new CsvExporter(), "txt", new TextExporter());

    public ReportServlet(App app) {
        super(app);
    }

    @Override
    protected void show(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int userId = user(request).id();
        ReportExporter exporter = EXPORTERS.get(param(request, "format"));
        if (exporter != null) {
            response.setContentType(exporter.contentType());
            response.setHeader("Content-Disposition", "attachment; filename=" + exporter.fileName());
            response.getWriter().write(exporter.export(app.finance.expenses(userId)));
            return;
        }
        Report report = app.reports.build(app.finance.expenses(userId), app.finance.budgets(userId),
                app.system.settings().warningPercent(), LocalDate.now());
        if ("/reports".equals(request.getServletPath())) {
            render(request, response, "Reports", FinanceViews.reports(report));
        } else {
            render(request, response, "Dashboard",
                    FinanceViews.dashboard(report, app.finance.goals(userId)));
        }
    }
}
