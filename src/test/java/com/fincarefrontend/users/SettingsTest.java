package com.fincarefrontend.users;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SettingsTest {
    @Test
    void blankPasswordDoesNotOverwriteCredentials() {
        var request = SettingsController.profile(" John ", "Doe", "j@example.org", "", "");
        assertEquals(Set.of("firstName", "lastName", "email"), request.keySet());
        assertEquals("John", request.get("firstName"));
    }

    @Test
    void validatesBothPasswordFields() {
        assertThrows(IllegalArgumentException.class, () -> SettingsController.profile("A", "B", "a@b", "123", "123"));
        assertThrows(IllegalArgumentException.class, () -> SettingsController.profile("A", "B", "a@b", "12345678", ""));
        assertEquals("12345678", SettingsController.profile("A", "B", "a@b", "12345678", "12345678").get("password"));
    }
}
