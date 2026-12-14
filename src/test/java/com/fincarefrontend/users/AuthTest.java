package com.fincarefrontend.users;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthTest {
    @Test
    void registrationOpensOnEighteenthBirthday() {
        var today = LocalDate.of(2026, 12, 9);
        assertTrue(AuthController.adult(today.minusYears(18), today));
        assertFalse(AuthController.adult(today.minusYears(18).plusDays(1), today));
        assertFalse(AuthController.adult(null, today));
    }

    @Test
    void registrationRequiresEightCharacterPassword() {
        assertFalse(AuthController.validPassword(null));
        assertFalse(AuthController.validPassword("        "));
        assertFalse(AuthController.validPassword("1234567"));
        assertTrue(AuthController.validPassword("12345678"));
    }
}
