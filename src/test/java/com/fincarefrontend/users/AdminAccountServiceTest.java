package com.fincarefrontend.users;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AdminAccountServiceTest {
    @Test
    void findsAccountOnLaterPageWithoutRenderingItsIdentifier() throws Exception {
        var mapper = new ObjectMapper();
        var first = mapper.createArrayNode();
        for (int i = 0; i < 100; i++) first.addObject().put("action", "USER_UPDATED");
        var last = mapper.createArrayNode();
        last.addObject().put("action", "ACCOUNT_CREATED").put("entityId", 789)
            .put("description", "Created EUR account").put("createdAt", "2026-12-09");
        var entries = AdminAccountService.collect(page -> page == 0 ? first : last);
        assertEquals(1, entries.size());
        assertEquals(789, entries.getFirst().id());
        assertFalse(entries.getFirst().toString().contains("789"));
    }

    @Test
    void newestEventDeterminesState() throws Exception {
        var events = new ObjectMapper().createArrayNode();
        for (String action : new String[]{"ACCOUNT_FROZEN", "ACCOUNT_ACTIVATED", "ACCOUNT_CREATED"}) {
            events.addObject().put("action", action).put("entityId", 42);
        }
        events.addObject().put("action", "ACCOUNT_CLOSED").put("entityId", 44);
        events.addObject().put("action", "ACCOUNT_CREATED").put("entityId", 44);
        var entries = AdminAccountService.collect(page -> events);
        assertEquals(1, entries.size());
        assertEquals("FROZEN", entries.getFirst().status());
    }

    @Test
    void frozenAccountWithoutCreationEventCanBeRestored() throws Exception {
        var events = new ObjectMapper().createArrayNode();
        events.addObject().put("entityId", 55).put("entityType", "ACCOUNT").put("action", "ACCOUNT_FROZEN");
        var entry = AdminAccountService.collect(page -> events).getFirst();
        assertEquals(55, entry.id());
        assertEquals("ACTIVE", AdminAccountService.expectedStatus(entry, "activate"));
        assertFalse(entry.toString().contains("55"));
    }

    @Test
    void pendingAccountCanBeApprovedButNotFrozen() throws Exception {
        var events = new ObjectMapper().createArrayNode();
        events.addObject().put("entityId", 91).put("action", "ACCOUNT_CREATED");
        var entry = AdminAccountService.collect(page -> events).getFirst();
        assertEquals("PENDING", entry.status());
        assertEquals("ACTIVE", AdminAccountService.expectedStatus(entry, "activate"));
        assertThrows(IllegalArgumentException.class, () -> AdminAccountService.expectedStatus(entry, "freeze"));
    }

    @Test
    void activationRequiresMatchingOwnerAccountAndStatus() {
        var entry = new AdminAccountService.Entry(81, "EUR", "FROZEN");
        var response = new ObjectMapper().createObjectNode().put("userId", 7).put("id", 81).put("status", "ACTIVE");
        assertThrows(IllegalStateException.class, () -> AdminAccountService.verified(8, entry, "ACTIVE", response));
        assertThrows(IllegalStateException.class, () -> AdminAccountService.verified(7, entry, "FROZEN", response));
        var active = AdminAccountService.verified(7, entry, "ACTIVE", response);
        assertEquals("FROZEN", AdminAccountService.expectedStatus(active, "freeze"));
        assertFalse(active.canActivate());
        response.put("id", 82);
        assertThrows(IllegalStateException.class, () -> AdminAccountService.verified(7, entry, "ACTIVE", response));
    }

    @Test
    void keepsNumberFromApprovedAccountWithoutPuttingItInTheList() {
        var entry = new AdminAccountService.Entry(75, "EUR", "PENDING");
        var result = new ObjectMapper().createObjectNode().put("userId", 6).put("id", 75)
                .put("status", "ACTIVE").put("currency", "EUR").put("accountNumber", "FC123456789")
                .put("balance", 15);
        var updated = AdminAccountService.verified(6, entry, "ACTIVE", result);
        assertEquals("FC123456789", updated.number());
        assertEquals("15", updated.balance());
        assertFalse(updated.toString().contains("FC123456789"));
    }

    @Test
    void doesNotInventDetailsFromAuditEvents() throws Exception {
        var events = new ObjectMapper().createArrayNode();
        events.addObject().put("entityId", 99).put("action", "ACCOUNT_CREATED")
                .put("description", "Created USD account").put("createdAt", "2026-10-12T10:00:00Z");
        var entry = AdminAccountService.collect(page -> events).getFirst();
        assertEquals("USD", entry.currency());
        assertTrue(entry.number().isEmpty());
        assertTrue(entry.balance().isEmpty());
        assertEquals("2026-10-12T10:00:00Z", entry.opened());
    }
}
