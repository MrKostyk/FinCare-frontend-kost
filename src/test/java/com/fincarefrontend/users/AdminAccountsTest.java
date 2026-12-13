package com.fincarefrontend.users;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AdminAccountsTest {
    @Test
    void findsAccountOnLaterPageWithoutRenderingItsIdentifier() throws Exception {
        var mapper = new ObjectMapper();
        var first = mapper.createArrayNode();
        for (int i = 0; i < 100; i++) first.addObject().put("action", "USER_UPDATED");
        var last = mapper.createArrayNode();
        last.addObject().put("action", "ACCOUNT_CREATED").put("entityId", 789)
            .put("description", "Created EUR account").put("createdAt", "2026-12-09");
        var entries = AdminAccounts.collect(page -> page == 0 ? first : last);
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
        var entries = AdminAccounts.collect(page -> events);
        assertEquals(1, entries.size());
        assertEquals("FROZEN", entries.getFirst().status());
    }

    @Test
    void frozenAccountWithoutCreationEventCanBeRestored() throws Exception {
        var events = new ObjectMapper().createArrayNode();
        events.addObject().put("entityId", 55).put("entityType", "ACCOUNT").put("action", "ACCOUNT_FROZEN");
        var entry = AdminAccounts.collect(page -> events).getFirst();
        assertEquals(55, entry.id());
        assertEquals("ACTIVE", AdminAccounts.expectedStatus(entry, "activate"));
        assertFalse(entry.toString().contains("55"));
    }

    @Test
    void pendingAccountCanBeApprovedButNotFrozen() throws Exception {
        var events = new ObjectMapper().createArrayNode();
        events.addObject().put("entityId", 91).put("action", "ACCOUNT_CREATED");
        var entry = AdminAccounts.collect(page -> events).getFirst();
        assertEquals("PENDING", entry.status());
        assertEquals("ACTIVE", AdminAccounts.expectedStatus(entry, "activate"));
        assertThrows(IllegalArgumentException.class, () -> AdminAccounts.expectedStatus(entry, "freeze"));
    }

    @Test
    void activationRequiresMatchingOwnerAccountAndStatus() {
        var entry = new AdminAccounts.Entry(81, "EUR", "FROZEN");
        var response = new ObjectMapper().createObjectNode().put("userId", 7).put("id", 81).put("status", "ACTIVE");
        assertThrows(IllegalStateException.class, () -> AdminAccounts.verified(8, entry, "ACTIVE", response));
        assertThrows(IllegalStateException.class, () -> AdminAccounts.verified(7, entry, "FROZEN", response));
        var active = AdminAccounts.verified(7, entry, "ACTIVE", response);
        assertEquals("FROZEN", AdminAccounts.expectedStatus(active, "freeze"));
        assertFalse(active.canActivate());
        response.put("id", 82);
        assertThrows(IllegalStateException.class, () -> AdminAccounts.verified(7, entry, "ACTIVE", response));
    }
}
