package com.fincarefrontend.users;

import java.time.Instant;

public record User(
        Long id,
        String email,
        String firstName,
        String lastName,
        Role role,
        Status status,
        Instant createdAt
) {

    public enum Role {
        CUSTOMER,
        ADMIN
    }

    public enum Status {
        ACTIVE,
        SUSPENDED,
        PENDING
    }

    public String fullName() {
        return ((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName)).strip();
    }

    public boolean active() {
        return status == Status.ACTIVE;
    }

    public boolean admin() {
        return role == Role.ADMIN;
    }
}
