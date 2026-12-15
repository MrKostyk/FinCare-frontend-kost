package com.fincarefrontend.users;

import com.fincarefrontend.api.BankApi;

import java.util.List;

public final class UserService {

    private final BankApi api;

    public UserService(BankApi api) {
        this.api = api;
    }

    public User profile() throws Exception {
        return api.get("users/me", User.class);
    }

    public User update(UpdateRequest request) throws Exception {
        return api.request("PUT", "users/me", request, User.class);
    }

    public List<User> all() throws Exception {
        return api.getList("users", User.class);
    }

    public User activate(long userId) throws Exception {
        return api.request("PATCH", "users/" + userId + "/activate", null, User.class);
    }

    public User deactivate(long userId) throws Exception {
        return api.request("PATCH", "users/" + userId + "/deactivate", null, User.class);
    }

    static UpdateRequest profile(String first, String last, String email, String password, String repeat) {
        if (first.isBlank() || last.isBlank() || first.length() > 100 || last.length() > 100
                || email.length() > 255 || !email.matches("[^@\\s]+@[^@\\s]+")) {
            throw new IllegalArgumentException("Check your name and email.");
        }

        if (!password.equals(repeat))
            throw new IllegalArgumentException("Passwords do not match.");

        String newPassword = null;

        if (!password.isEmpty()) {
            if (password.isBlank() || password.length() < 8) {
                throw new IllegalArgumentException("Use at least eight characters.");
            }
            newPassword = password;
        }

        return new UpdateRequest(email, newPassword, first.strip(), last.strip());
    }

    public record UpdateRequest(String email, String password, String firstName, String lastName) {
    }
}
