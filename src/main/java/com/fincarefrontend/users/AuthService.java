package com.fincarefrontend.users;

import com.fincarefrontend.api.BankApi;

import java.time.LocalDate;

public final class AuthService {

    private final BankApi api;

    public AuthService(BankApi api) {
        this.api = api;
    }

    public AuthResponse login(String email, String password) throws Exception {
        return api.request("POST", "auth/login", new LoginRequest(email, password), AuthResponse.class);
    }

    public User register(RegisterRequest request) throws Exception {
        return api.request("POST", "auth/register", request, User.class);
    }

    public static boolean adult(LocalDate birthday, LocalDate today) {
        return birthday != null && !birthday.plusYears(18).isAfter(today);
    }

    public static boolean validPassword(String value) {
        return value != null && !value.isBlank() && value.length() >= 8;
    }

    public record LoginRequest(String email, String password) {
    }

    public record RegisterRequest(String email, String password, String firstName, String lastName) {
    }

    public record AuthResponse(String token, User user) {
    }
}
