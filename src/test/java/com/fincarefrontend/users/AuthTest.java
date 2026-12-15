package com.fincarefrontend.users;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthTest {

    @Test
    void registrationOpensOnEighteenthBirthday() {
        var today = LocalDate.of(2026, 12, 9);

        assertTrue(AuthService.adult(today.minusYears(18), today));
        assertFalse(AuthService.adult(today.minusYears(18).plusDays(1), today));
        assertFalse(AuthService.adult(null, today));
    }

    @Test
    void registrationRequiresEightCharacterPassword() {
        assertFalse(AuthService.validPassword(null));
        assertFalse(AuthService.validPassword("        "));
        assertFalse(AuthService.validPassword("1234567"));
        assertTrue(AuthService.validPassword("12345678"));
    }
}
