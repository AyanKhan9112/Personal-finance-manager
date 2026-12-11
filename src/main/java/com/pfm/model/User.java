package com.pfm.model;

/** Common state of every account. Subclasses decide what the account may do. */
public abstract class User {
    private final int id;
    private final String name;
    private final String email;
    private final String passwordHash;
    private final boolean active;

    protected User(int id, String name, String email, String passwordHash, boolean active) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.active = active;
    }

    /** Factory that picks the subclass from the stored role. */
    public static User of(Role role, int id, String name, String email, String hash, boolean active) {
        return role == Role.ADMIN
                ? new AdminUser(id, name, email, hash, active)
                : new RegularUser(id, name, email, hash, active);
    }

    public abstract Role role();

    public boolean canAccessAdmin() {
        return false;
    }

    public int id() { return id; }
    public String name() { return name; }
    public String email() { return email; }
    public String passwordHash() { return passwordHash; }
    public boolean active() { return active; }
}
