package com.pfm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pfm.web.App;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** End to end tests against a real servlet container. */
class WebTest {
    @TempDir
    Path folder;
    private App app;
    private Tomcat tomcat;
    private String base;

    @BeforeEach
    void start() throws Exception {
        app = new App(folder.resolve("web.db").toString());
        app.users.ensureAdmin("admin@example.com", "admin-pass-1");
        tomcat = Main.start(app, 0);
        base = "http://127.0.0.1:" + tomcat.getConnector().getLocalPort();
    }

    @AfterEach
    void stop() throws Exception {
        tomcat.stop();
        tomcat.destroy();
        app.close();
    }

    /** A browser with its own cookies. */
    private final class Browser {
        private final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NORMAL).build();
        private String csrf = "";

        HttpResponse<String> get(String path) throws Exception {
            return remember(client.send(HttpRequest.newBuilder(URI.create(base + path)).build(),
                    HttpResponse.BodyHandlers.ofString()));
        }

        HttpResponse<String> post(String path, String... pairs) throws Exception {
            StringBuilder body = new StringBuilder("csrf=" + csrf);
            for (int i = 0; i < pairs.length; i += 2) {
                body.append('&').append(pairs[i]).append('=')
                        .append(URLEncoder.encode(pairs[i + 1], StandardCharsets.UTF_8));
            }
            HttpRequest request = HttpRequest.newBuilder(URI.create(base + path))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
            return remember(client.send(request, HttpResponse.BodyHandlers.ofString()));
        }

        private HttpResponse<String> remember(HttpResponse<String> response) {
            Matcher matcher = Pattern.compile("name=\"csrf\" value=\"([^\"]+)\"").matcher(response.body());
            if (matcher.find()) {
                csrf = matcher.group(1);
            }
            return response;
        }

        void signIn(String email, String password) throws Exception {
            get("/login");
            post("/login", "email", email, "password", password);
        }
    }

    private Browser newUser() throws Exception {
        Browser browser = new Browser();
        browser.get("/register");
        browser.post("/register", "name", "Asha", "email", "asha@example.com", "password", "password123");
        browser.signIn("asha@example.com", "password123");
        return browser;
    }

    @Test
    void fullUserJourneyAndEveryPageLoads() throws Exception {
        Browser browser = newUser();
        String page = browser.post("/expenses", "id", "0", "title", "<script>x</script>", "amount", "250",
                "category", "FOOD", "method", "UPI", "date", "2026-12-10", "notes", "").body();
        assertTrue(page.contains("&lt;script&gt;"));
        assertFalse(page.contains("<script>x"));

        browser.post("/budgets", "id", "0", "category", "FOOD", "amount", "200",
                "start", "2026-12-01", "end", "2026-12-31");
        assertTrue(browser.get("/budgets").body().contains("EXCEEDED"));

        browser.post("/goals", "id", "0", "title", "Trip", "target", "1000", "deadline", "2027-06-01");
        assertTrue(browser.get("/goals").body().contains("Trip"));

        for (String path : new String[] {"/", "/dashboard", "/expenses", "/budgets", "/goals",
                "/reports", "/profile"}) {
            assertEquals(200, browser.get(path).statusCode(), path);
        }
        assertTrue(browser.get("/reports?format=csv").body().startsWith("Date,Title"));
        assertEquals(403, browser.get("/admin").statusCode());
    }

    @Test
    void anonymousAndForgedRequestsAreRejected() throws Exception {
        Browser browser = new Browser();
        assertTrue(browser.get("/expenses").body().contains("Welcome back"));
        browser.csrf = "forged";
        assertEquals(403, browser.post("/login", "email", "a@b.co", "password", "x").statusCode());
    }

    @Test
    void adminControlsAreEnforced() throws Exception {
        Browser user = newUser();
        Browser admin = new Browser();
        admin.signIn("admin@example.com", "admin-pass-1");
        assertEquals(200, admin.get("/admin").statusCode());

        admin.post("/admin", "action", "settings", "maintenance", "on", "warningPercent", "80");
        assertEquals(503, user.get("/dashboard").statusCode());
        admin.post("/admin", "action", "settings", "warningPercent", "80");

        Browser stranger = new Browser();
        stranger.get("/register");
        assertTrue(stranger.post("/register", "name", "N", "email", "n@example.com",
                "password", "password123").body().contains("Registration is closed"));

        int userId = app.users.all().stream().filter(u -> !u.canAccessAdmin()).findFirst().orElseThrow().id();
        admin.post("/admin", "action", "disable", "id", String.valueOf(userId));
        assertTrue(user.get("/dashboard").body().contains("Welcome back"));
    }
}
