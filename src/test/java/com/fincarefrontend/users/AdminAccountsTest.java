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
}
