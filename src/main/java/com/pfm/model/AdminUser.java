package com.pfm.model;

public class AdminUser extends User {
    public AdminUser(int id, String name, String email, String passwordHash, boolean active) {
        super(id, name, email, passwordHash, active);
    }

    @Override
    public Role role() {
        return Role.ADMIN;
    }

    @Override
    public boolean canAccessAdmin() {
        return true;
    }
}
