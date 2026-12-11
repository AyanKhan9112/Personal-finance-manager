package com.pfm.dao;

import com.pfm.model.AuditEntry;
import com.pfm.model.Settings;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Settings and audit log tables. */
public class SystemDao {
    private final Database db;

    public SystemDao(Database db) {
        this.db = db;
    }

    public Settings settings() {
        Map<String, String> values = new HashMap<>();
        db.query("SELECT name, value FROM settings",
                r -> values.put(r.getString("name"), r.getString("value")));
        return new Settings(
                Boolean.parseBoolean(values.getOrDefault("registrationOpen", "true")),
                Boolean.parseBoolean(values.getOrDefault("maintenance", "false")),
                Integer.parseInt(values.getOrDefault("warningPercent", "80")));
    }

    public void save(Settings s) {
        put("registrationOpen", String.valueOf(s.registrationOpen()));
        put("maintenance", String.valueOf(s.maintenance()));
        put("warningPercent", String.valueOf(s.warningPercent()));
    }

    private void put(String name, String value) {
        db.update("INSERT INTO settings(name,value) VALUES(?,?) "
                + "ON CONFLICT(name) DO UPDATE SET value=excluded.value", name, value);
    }

    public void addAudit(AuditEntry e) {
        db.update("INSERT INTO audit_log(actor,action,at) VALUES(?,?,?)", e.actor(), e.action(), e.at());
    }

    public List<AuditEntry> recentAudit(int limit) {
        return db.query("SELECT * FROM audit_log ORDER BY id DESC LIMIT ?",
                r -> new AuditEntry(r.getString("actor"), r.getString("action"), r.getString("at")),
                limit);
    }
}
