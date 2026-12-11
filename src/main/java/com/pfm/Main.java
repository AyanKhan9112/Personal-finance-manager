package com.pfm;

import com.pfm.web.AdminServlet;
import com.pfm.web.App;
import com.pfm.web.AuthServlet;
import com.pfm.web.BudgetServlet;
import com.pfm.web.ExpenseServlet;
import com.pfm.web.GoalServlet;
import com.pfm.web.ProfileServlet;
import com.pfm.web.ReportServlet;
import com.pfm.web.SecurityFilter;
import jakarta.servlet.http.HttpServlet;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;

/** Starts an embedded Tomcat servlet container. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
        App app = new App(env("PFM_DB", "finance.db"));
        String adminEmail = System.getenv("PFM_ADMIN_EMAIL");
        String adminPassword = System.getenv("PFM_ADMIN_PASSWORD");
        if (adminEmail != null && adminPassword != null) {
            app.users.ensureAdmin(adminEmail, adminPassword);
        }
        Tomcat tomcat = start(app, Integer.parseInt(env("PORT", "8080")));
        Runtime.getRuntime().addShutdownHook(new Thread(app::close));
        System.out.println("Running at http://localhost:" + tomcat.getConnector().getLocalPort());
        tomcat.getServer().await();
    }

    /** Port 0 picks a free port (used by tests). */
    public static Tomcat start(App app, int port) throws IOException, LifecycleException {
        File work = Files.createTempDirectory("pfm-tomcat").toFile();
        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(work.getAbsolutePath());
        tomcat.setPort(port);
        tomcat.getConnector().setProperty("address", "127.0.0.1");
        Context context = tomcat.addContext("", work.getAbsolutePath());
        context.setSessionTimeout(30);
        context.setUseHttpOnly(true);

        FilterDef filter = new FilterDef();
        filter.setFilterName("security");
        filter.setFilter(new SecurityFilter(app));
        context.addFilterDef(filter);
        FilterMap mapping = new FilterMap();
        mapping.setFilterName("security");
        mapping.addURLPattern("/*");
        context.addFilterMap(mapping);

        servlet(context, "auth", new AuthServlet(app), "/login", "/register", "/logout");
        servlet(context, "reports", new ReportServlet(app), "", "/dashboard", "/reports");
        servlet(context, "expenses", new ExpenseServlet(app), "/expenses");
        servlet(context, "budgets", new BudgetServlet(app), "/budgets");
        servlet(context, "goals", new GoalServlet(app), "/goals");
        servlet(context, "profile", new ProfileServlet(app), "/profile");
        servlet(context, "admin", new AdminServlet(app), "/admin");

        tomcat.start();
        return tomcat;
    }

    private static void servlet(Context context, String name, HttpServlet servlet, String... paths) {
        Tomcat.addServlet(context, name, servlet);
        for (String path : paths) {
            context.addServletMappingDecoded(path, name);
        }
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
