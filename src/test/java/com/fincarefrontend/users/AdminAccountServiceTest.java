package com.fincarefrontend.users;

import com.fincarefrontend.accounts.Account;
import com.fincarefrontend.audits.Audit;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class AdminAccountServiceTest {

    @Test
    void findsAccountOnLaterPageWithoutRenderingItsIdentifier() throws Exception {
        var first = IntStream.range(0, 100)
                .mapToObj(i -> new Audit(null, 1L, "USER_UPDATED", "USER", null, null, null))
                .toList();
        var last = List.of(new Audit(null, 1L, "ACCOUNT_CREATED", "ACCOUNT", 789L,
                "Created EUR account", Instant.parse("2026-12-09T10:00:00Z")));
        var entries = AdminAccountService.collect(page -> page == 0 ? first : last);

        assertEquals(1, entries.size());
        assertEquals(789L, entries.getFirst().id());
        assertFalse(entries.getFirst().toString().contains("789"));
    }

    @Test
    void newestEventDeterminesState() throws Exception {
        var events = List.of(
                audit("ACCOUNT_FROZEN", 42L),
                audit("ACCOUNT_ACTIVATED", 42L),
                audit("ACCOUNT_CREATED", 42L),
                audit("ACCOUNT_CLOSED", 44L),
                audit("ACCOUNT_CREATED", 44L));
        var entries = AdminAccountService.collect(page -> events);

        assertEquals(1, entries.size());
        assertEquals(Account.Status.FROZEN, entries.getFirst().status());
    }

    @Test
    void frozenAccountWithoutCreationEventCanBeRestored() throws Exception {
        var events = List.of(audit("ACCOUNT_FROZEN", 55L));
        var entry = AdminAccountService.collect(page -> events).getFirst();

        assertEquals(55L, entry.id());
        assertEquals("ACTIVE", AdminAccountService.expectedStatus(entry, "activate"));
        assertFalse(entry.toString().contains("55"));
    }

    @Test
    void pendingAccountCanBeApprovedButNotFrozen() throws Exception {
        var events = List.of(audit("ACCOUNT_CREATED", 91L));
        var entry = AdminAccountService.collect(page -> events).getFirst();

        assertEquals(Account.Status.PENDING, entry.status());
        assertEquals("ACTIVE", AdminAccountService.expectedStatus(entry, "activate"));
        assertThrows(IllegalArgumentException.class,
                () -> AdminAccountService.expectedStatus(entry, "freeze"));
    }

    @Test
    void activationRequiresMatchingOwnerAccountAndStatus() {
        var entry = new AdminAccountService.Entry(81L, "EUR", Account.Status.FROZEN);
        var response = account(81L, 7L, Account.Status.ACTIVE);

        assertThrows(IllegalStateException.class,
                () -> AdminAccountService.verified(8L, entry, "ACTIVE", response));
        assertThrows(IllegalStateException.class,
                () -> AdminAccountService.verified(7L, entry, "FROZEN", response));

        var active = AdminAccountService.verified(7L, entry, "ACTIVE", response);

        assertEquals("FROZEN", AdminAccountService.expectedStatus(active, "freeze"));
        assertFalse(active.canActivate());

        var wrongId = account(82L, 7L, Account.Status.ACTIVE);
        assertThrows(IllegalStateException.class,
                () -> AdminAccountService.verified(7L, entry, "ACTIVE", wrongId));
    }

    @Test
    void keepsNumberFromApprovedAccountWithoutPuttingItInTheList() {
        var entry = new AdminAccountService.Entry(75L, "EUR", Account.Status.PENDING);
        var response = new Account(75L, 6L, "FC123456789", Account.Currency.EUR,
                new BigDecimal("15"), Account.Status.ACTIVE, null);
        var updated = AdminAccountService.verified(6L, entry, "ACTIVE", response);

        assertEquals("FC123456789", updated.number());
        assertEquals("15", updated.balance());
        assertFalse(updated.toString().contains("FC123456789"));
    }

    @Test
    void doesNotInventDetailsFromAuditEvents() throws Exception {
        var events = List.of(new Audit(null, 1L, "ACCOUNT_CREATED", "ACCOUNT", 99L,
                "Created USD account", Instant.parse("2026-10-12T10:00:00Z")));
        var entry = AdminAccountService.collect(page -> events).getFirst();

        assertEquals("USD", entry.currency());
        assertTrue(entry.number().isEmpty());
        assertTrue(entry.balance().isEmpty());
        assertEquals("2026-10-12T10:00:00Z", entry.opened());
    }

    private static Audit audit(String action, long entityId) {
        return new Audit(null, 1L, action, "ACCOUNT", entityId, null, null);
    }

    private static Account account(long id, long owner, Account.Status status) {
        return new Account(id, owner, "FC123456789", Account.Currency.EUR,
                BigDecimal.TEN, status, null);
    }
}
