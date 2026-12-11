package com.pfm.model;

public class RegularUser extends User {
    public RegularUser(int id, String name, String email, String passwordHash, boolean active) {
        super(id, name, email, passwordHash, active);
    }

    @Override
    public Role role() {
        return Role.USER;
    }
}
