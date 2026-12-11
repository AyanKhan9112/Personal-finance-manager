package com.pfm.dao;

import com.pfm.model.Role;
import com.pfm.model.User;
import java.util.List;
import java.util.Optional;

public class UserDao {
    private static final RowMapper<User> MAPPER = r -> User.of(Role.valueOf(r.getString("role")),
            r.getInt("id"), r.getString("name"), r.getString("email"),
            r.getString("password_hash"), r.getInt("active") == 1);

    private final Database db;

    public UserDao(Database db) {
        this.db = db;
    }

    public void insert(String name, String email, String passwordHash, Role role) {
        db.update("INSERT INTO users(name,email,password_hash,role) VALUES(?,?,?,?)",
                name, email, passwordHash, role.name());
    }

    public Optional<User> findByEmail(String email) {
        return db.queryOne("SELECT * FROM users WHERE email=?", MAPPER, email);
    }

    public Optional<User> findById(int id) {
        return db.queryOne("SELECT * FROM users WHERE id=?", MAPPER, id);
    }

    public List<User> findAll() {
        return db.query("SELECT * FROM users ORDER BY id", MAPPER);
    }

    public void rename(int id, String name) {
        db.update("UPDATE users SET name=? WHERE id=?", name, id);
    }

    public void setPassword(int id, String passwordHash) {
        db.update("UPDATE users SET password_hash=? WHERE id=?", passwordHash, id);
    }

    public void setActive(int id, boolean active) {
        db.update("UPDATE users SET active=? WHERE id=?", active ? 1 : 0, id);
    }

    public void setRole(int id, Role role) {
        db.update("UPDATE users SET role=? WHERE id=?", role.name(), id);
    }

    public void delete(int id) {
        db.update("DELETE FROM users WHERE id=?", id);
    }
}
