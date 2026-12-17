import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Local web server using only Java's built-in HttpServer.
 * No Spring Boot, no Servlets, no database.
 *
 * Routes:
 *   GET  /               home  (Feature 2 – live stats)
 *   GET  /register       registration form
 *   POST /register       save donor  (Feature 1)
 *   GET  /donors         donor list  (Feature 2)
 *   GET  /donors?group=  search by blood group  (Feature 3)
 *   GET  /toggle?phone=  switch availability  (Bonus feature)
 *   GET  /donate         donation form
 *   POST /donate         record donation  (Feature 4)
 *   GET  /camps          camp form + records  (Feature 5)
 *   POST /camps          save camp
 *   GET  /style.css      stylesheet
 */
public class WebServer {

    private final int port;
    private final DataManager data;
    private final TemplateEngine templates = new TemplateEngine();

    public WebServer(int port, DataManager data) {
        this.port = port;
        this.data = data;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", this::route);
        server.setExecutor(null);
        server.start();
        System.out.println("=========================================");
        System.out.println("  Blood Donation Camp Management System");
        System.out.println("  Running at http://localhost:" + port);
        System.out.println("  Press Ctrl+C to stop.");
        System.out.println("  All data is FAKE sample data, in memory.");
        System.out.println("=========================================");
    }

    // ------------------------------------------------------------------ routing

    private void route(HttpExchange ex) throws IOException {
        try {
            String path   = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();

            if ("/style.css".equals(path)) {
                sendCss(ex);
            } else if ("/".equals(path) || "/index.html".equals(path)) {
                showHome(ex);
            } else if ("/register".equals(path) && "GET".equals(method)) {
                showRegister(ex, "");
            } else if ("/register".equals(path) && "POST".equals(method)) {
                handleRegister(ex);
            } else if ("/donors".equals(path)) {
                showDonors(ex, "", ex.getRequestURI().getRawQuery());
            } else if ("/toggle".equals(path)) {
                handleToggle(ex);
            } else if ("/donate".equals(path) && "GET".equals(method)) {
                showDonate(ex, "");
            } else if ("/donate".equals(path) && "POST".equals(method)) {
                handleDonate(ex);
            } else if ("/camps".equals(path) && "GET".equals(method)) {
                showCamps(ex, "");
            } else if ("/camps".equals(path) && "POST".equals(method)) {
                handleCamps(ex);
            } else {
                sendPage(ex, 404, templates.render("message.html",
                        msg("error", "🔍 Page not found. Use the menu above to navigate.")));
            }
        } catch (Exception e) {
            String safe = HttpUtils.htmlEncode(String.valueOf(e.getMessage()));
            sendPage(ex, 500, templates.render("message.html",
                    msg("error", "⚠️ Unexpected server error: " + safe)));
        }
    }

    // ------------------------------------------------------------------ pages

    private void showHome(HttpExchange ex) throws IOException {
        Map<String, String> v = new HashMap<>();
        v.put("STATS_DONORS",    String.valueOf(data.getAllDonors().size()));
        v.put("STATS_AVAILABLE", String.valueOf(data.countAvailableDonors()));
        v.put("STATS_CAMPS",     String.valueOf(data.getAllCamps().size()));
        v.put("STATS_DONATIONS", String.valueOf(data.getAllDonations().size()));
        v.put("MESSAGE", "");
        sendPage(ex, 200, templates.render("index.html", v));
    }

    private void showRegister(HttpExchange ex, String msgHtml) throws IOException {
        sendPage(ex, 200, templates.render("register.html", msgHtml));
    }

    private void handleRegister(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtils.parseForm(HttpUtils.readRequestBody(ex.getRequestBody()));
        String msgHtml;
        try {
            Donor d = data.registerDonor(
                    form.getOrDefault("name", ""),
                    form.getOrDefault("phone", ""),
                    form.getOrDefault("bloodgroup", ""),
                    form.getOrDefault("availability", ""));
            msgHtml = msg("success",
                    "✅ Donor registered successfully! &nbsp;"
                    + HttpUtils.htmlEncode(d.getSummary()));
        } catch (ValidationException e) {
            msgHtml = msg("error", "❌ " + HttpUtils.htmlEncode(e.getMessage()));
        }
        sendPage(ex, 200, templates.render("register.html", msgHtml));
    }

    private void showDonors(HttpExchange ex, String msgHtml, String rawQuery) throws IOException {
        Map<String, String> query  = HttpUtils.parseForm(rawQuery);
        String groupParam          = query.getOrDefault("group", "");
        String title               = "All Registered Donors";
        List<Donor> list           = data.getAllDonors();

        if (!groupParam.trim().isEmpty()) {
            try {
                BloodGroup g = BloodGroup.fromCode(groupParam);
                list  = data.searchAvailableDonors(g);
                title = "Available Donors — Blood Group " + HttpUtils.htmlEncode(g.getCode());
            } catch (IllegalArgumentException e) {
                msgHtml = msg("error", "❌ " + HttpUtils.htmlEncode(e.getMessage()));
            }
        }

        StringBuilder rows = new StringBuilder();
        if (list.isEmpty()) {
            rows.append("<tr class='empty-row'><td colspan='6'>No donors found.</td></tr>");
        }
        for (Donor d : list) {
            String statusHtml = d.getAvailability() == AvailabilityStatus.AVAILABLE
                    ? "<span class='status-available'>✅ Available</span>"
                    : "<span class='status-unavailable'>❌ Not available</span>";

            rows.append("<tr>")
                .append("<td>").append(HttpUtils.htmlEncode(d.getName())).append("</td>")
                .append("<td>").append(HttpUtils.htmlEncode(d.getPhone())).append("</td>")
                .append("<td><span class='badge-blood'>")
                    .append(HttpUtils.htmlEncode(d.getBloodGroup().getCode()))
                    .append("</span></td>")
                .append("<td>").append(statusHtml).append("</td>")
                .append("<td style='text-align:center;font-weight:700'>")
                    .append(d.getDonationCount()).append("</td>")
                .append("<td><a class='btn btn-toggle btn-sm' href='/toggle?phone=")
                    .append(HttpUtils.htmlEncode(d.getPhone()))
                    .append("'>🔄 Toggle</a></td>")
                .append("</tr>");
        }

        Map<String, String> v = new HashMap<>();
        v.put("MESSAGE",    msgHtml);
        v.put("LIST_TITLE", title);
        v.put("DONOR_ROWS", rows.toString());
        sendPage(ex, 200, templates.render("donors.html", v));
    }

    private void handleToggle(HttpExchange ex) throws IOException {
        String rawQuery = ex.getRequestURI().getRawQuery();
        Map<String, String> query = HttpUtils.parseForm(rawQuery);
        String msgHtml;
        try {
            String phone = query.getOrDefault("phone", "");
            data.toggleAvailability(phone);
            Donor d = data.findDonorByPhone(phone);
            msgHtml = msg("success",
                    "✅ Availability updated for "
                    + HttpUtils.htmlEncode(d != null ? d.getName() : phone)
                    + " — now: " + (d != null ? d.getAvailability().getLabel() : ""));
        } catch (ValidationException e) {
            msgHtml = msg("error", "❌ " + HttpUtils.htmlEncode(e.getMessage()));
        }
        showDonors(ex, msgHtml, null);
    }

    private void showDonate(HttpExchange ex, String msgHtml) throws IOException {
        Map<String, String> v = new HashMap<>();
        v.put("MESSAGE", msgHtml);

        StringBuilder donorOpts = new StringBuilder();
        for (Donor d : data.getAllDonors()) {
            donorOpts.append("<option value='")
                     .append(HttpUtils.htmlEncode(d.getPhone())).append("'>")
                     .append(HttpUtils.htmlEncode(d.getName()))
                     .append(" — ").append(d.getBloodGroup().getCode())
                     .append("</option>");
        }
        v.put("DONOR_OPTIONS", donorOpts.toString());

        StringBuilder campOpts = new StringBuilder();
        for (Camp c : data.getAllCamps()) {
            campOpts.append("<option value='").append(c.getId()).append("'>")
                    .append(HttpUtils.htmlEncode(c.getName()))
                    .append(" (").append(HttpUtils.htmlEncode(c.getDate())).append(")")
                    .append("</option>");
        }
        v.put("CAMP_OPTIONS", campOpts.toString());

        sendPage(ex, 200, templates.render("donate.html", v));
    }

    private void handleDonate(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtils.parseForm(HttpUtils.readRequestBody(ex.getRequestBody()));
        String msgHtml;
        try {
            int campId = Integer.parseInt(form.getOrDefault("campid", "").trim());
            Donation don = data.recordDonation(form.getOrDefault("phone", ""), campId);
            msgHtml = msg("success",
                    "✅ Donation #" + don.getId() + " recorded — "
                    + HttpUtils.htmlEncode(don.getDonorName())
                    + " at " + HttpUtils.htmlEncode(don.getCampName())
                    + " on " + don.getDate() + ".");
        } catch (ValidationException e) {
            msgHtml = msg("error", "❌ " + HttpUtils.htmlEncode(e.getMessage()));
        } catch (NumberFormatException e) {
            msgHtml = msg("error", "❌ Please choose a donor and a camp before submitting.");
        }
        showDonate(ex, msgHtml);
    }

    private void showCamps(HttpExchange ex, String msgHtml) throws IOException {
        Map<String, String> v = new HashMap<>();
        v.put("MESSAGE", msgHtml);

        // Camp rows
        StringBuilder campRows = new StringBuilder();
        List<Camp> camps = data.getAllCamps();
        if (camps.isEmpty()) {
            campRows.append("<tr class='empty-row'><td colspan='4'>No camps added yet.</td></tr>");
        } else {
            for (Camp c : camps) {
                campRows.append("<tr>")
                    .append("<td>#").append(c.getId()).append("</td>")
                    .append("<td>").append(HttpUtils.htmlEncode(c.getName())).append("</td>")
                    .append("<td>").append(HttpUtils.htmlEncode(c.getLocation())).append("</td>")
                    .append("<td>").append(HttpUtils.htmlEncode(c.getDate())).append("</td>")
                    .append("</tr>");
            }
        }

        // Donation rows
        StringBuilder donRows = new StringBuilder();
        List<Donation> donations = data.getAllDonations();
        if (donations.isEmpty()) {
            donRows.append("<tr class='empty-row'><td colspan='5'>No donations recorded yet.</td></tr>");
        } else {
            for (Donation don : donations) {
                donRows.append("<tr>")
                    .append("<td>#").append(don.getId()).append("</td>")
                    .append("<td>").append(HttpUtils.htmlEncode(don.getDonorName())).append("</td>")
                    .append("<td><span class='badge-blood'>")
                        .append(HttpUtils.htmlEncode(don.getBloodGroupCode()))
                        .append("</span></td>")
                    .append("<td>").append(HttpUtils.htmlEncode(don.getCampName())).append("</td>")
                    .append("<td>").append(don.getDate()).append("</td>")
                    .append("</tr>");
            }
        }

        v.put("CAMP_ROWS",     campRows.toString());
        v.put("DONATION_ROWS", donRows.toString());
        sendPage(ex, 200, templates.render("camps.html", v));
    }

    private void handleCamps(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtils.parseForm(HttpUtils.readRequestBody(ex.getRequestBody()));
        String msgHtml;
        try {
            Camp c = data.addCamp(
                    form.getOrDefault("name", ""),
                    form.getOrDefault("location", ""),
                    form.getOrDefault("date", ""));
            msgHtml = msg("success",
                    "✅ Camp added: " + HttpUtils.htmlEncode(c.getName())
                    + " at " + HttpUtils.htmlEncode(c.getLocation())
                    + " on " + HttpUtils.htmlEncode(c.getDate()) + ".");
        } catch (ValidationException e) {
            msgHtml = msg("error", "❌ " + HttpUtils.htmlEncode(e.getMessage()));
        }
        showCamps(ex, msgHtml);
    }

    // ------------------------------------------------------------------ helpers

    private String msg(String type, String text) {
        if (text == null || text.isEmpty()) return "";
        return "<div class='message " + type + "'>" + text + "</div>";
    }

    private void sendPage(HttpExchange ex, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    private void sendCss(HttpExchange ex) throws IOException {
        byte[] bytes = Files.readAllBytes(Path.of("web", "css", "style.css"));
        ex.getResponseHeaders().set("Content-Type", "text/css; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}

