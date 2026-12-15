package com.fincarefrontend.users;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SettingsTest {

    @Test
    void blankPasswordDoesNotOverwriteCredentials() {
        var request = UserService.profile(" John ", "Doe", "j@example.org", "", "");

        assertNull(request.password());
        assertEquals("John", request.firstName());
        assertEquals("Doe", request.lastName());
        assertEquals("j@example.org", request.email());
    }

    @Test
    void validatesBothPasswordFields() {
        assertThrows(IllegalArgumentException.class,
                () -> UserService.profile("A", "B", "a@b", "123", "123"));
        assertThrows(IllegalArgumentException.class,
                () -> UserService.profile("A", "B", "a@b", "12345678", ""));
        assertEquals("12345678",
                UserService.profile("A", "B", "a@b", "12345678", "12345678").password());
    }
}
