package com.pfm.service;

import com.pfm.dao.SystemDao;
import com.pfm.dao.UserDao;
import com.pfm.exception.NotFoundException;
import com.pfm.exception.ValidationException;
import com.pfm.model.Role;
import com.pfm.model.Settings;
import com.pfm.model.User;
import com.pfm.util.PasswordHasher;
import java.time.Clock;
import java.util.List;
import java.util.Optional;

/** Registration, login, profile and administration of accounts. */
public class UserService {
    private final UserDao users;
    private final SystemDao system;
    private final AuditLogger audit;
    private final LoginLimiter limiter = new LoginLimiter(Clock.systemUTC());

    public UserService(UserDao users, SystemDao system, AuditLogger audit) {
        this.users = users;
        this.system = system;
        this.audit = audit;
    }

    public void register(String name, String email, String password) {
        if (!system.settings().registrationOpen()) {
            throw new ValidationException("Registration is closed by the administrator");
        }
        create(name, email, password, Role.USER);
    }

    /** Creates the first administrator from start-up configuration. Does nothing if the email exists. */
    public void ensureAdmin(String email, String password) {
        if (users.findByEmail(normalise(email)).isEmpty()) {
            create("Administrator", email, password, Role.ADMIN);
        }
    }

    private synchronized void create(String name, String email, String password, Role role) {
        String cleanEmail = normalise(email);
        if (!cleanEmail.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") || cleanEmail.length() > 120) {
            throw new ValidationException("Enter a valid email address");
        }
        if (users.findByEmail(cleanEmail).isPresent()) {
            throw new ValidationException("An account with this email already exists");
        }
        users.insert(Validator.text(name, "Name", 80), cleanEmail,
                PasswordHasher.hash(checkPassword(password)), role);
        audit.log(cleanEmail, "REGISTERED");
    }

    public User login(String email, String password) {
        String cleanEmail = normalise(email);
        if (limiter.isLocked(cleanEmail)) {
            throw new ValidationException("Too many failed attempts. Try again in 10 minutes");
        }
        Optional<User> user = users.findByEmail(cleanEmail)
                .filter(u -> PasswordHasher.matches(password, u.passwordHash()));
        if (user.isEmpty()) {
            limiter.recordFailure(cleanEmail);
            audit.log(cleanEmail, "LOGIN_FAILED");
            throw new ValidationException("Wrong email or password");
        }
        if (!user.get().active()) {
            throw new ValidationException("This account is disabled");
        }
        limiter.reset(cleanEmail);
        audit.log(cleanEmail, "LOGIN");
        return user.get();
    }

    public Optional<User> find(int id) {
        return users.findById(id);
    }

    public void rename(User user, String name) {
        users.rename(user.id(), Validator.text(name, "Name", 80));
    }

    public void changePassword(User user, String current, String next) {
        if (!PasswordHasher.matches(current, user.passwordHash())) {
            throw new ValidationException("Current password is wrong");
        }
        users.setPassword(user.id(), PasswordHasher.hash(checkPassword(next)));
        audit.log(user.email(), "PASSWORD_CHANGED");
    }

    // --- administration ---

    public List<User> all() {
        return users.findAll();
    }

    public void setActive(User admin, int targetId, boolean active) {
        User target = target(admin, targetId);
        users.setActive(targetId, active);
        audit.log(admin.email(), (active ? "ENABLED " : "DISABLED ") + target.email());
    }

    public void setRole(User admin, int targetId, Role role) {
        User target = target(admin, targetId);
        users.setRole(targetId, role);
        audit.log(admin.email(), "ROLE " + role + " " + target.email());
    }

    public void delete(User admin, int targetId) {
        User target = target(admin, targetId);
        users.delete(targetId);
        audit.log(admin.email(), "DELETED " + target.email());
    }

    public void saveSettings(User admin, Settings settings) {
        requireAdmin(admin);
        if (settings.warningPercent() < 1 || settings.warningPercent() > 100) {
            throw new ValidationException("Warning level must be between 1 and 100");
        }
        system.save(settings);
        audit.log(admin.email(), "SETTINGS_CHANGED");
    }

    private User target(User admin, int targetId) {
        requireAdmin(admin);
        if (admin.id() == targetId) {
            throw new ValidationException("You cannot change your own admin account");
        }
        return users.findById(targetId).orElseThrow(() -> new NotFoundException("User"));
    }

    private static void requireAdmin(User user) {
        if (!user.canAccessAdmin()) {
            throw new ValidationException("Administrator access is required");
        }
    }

    private static String normalise(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private static String checkPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 100) {
            throw new ValidationException("Password must have 8 to 100 characters");
        }
        return password;
    }
}
