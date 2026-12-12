package com.fincarefrontend.users;

import com.fincarefrontend.api.UsersFetcher;
import java.util.ArrayList;
import java.util.List;

import com.fincarefrontend.Language;
import java.util.HashMap;
import java.util.Map;

public final class AdminAccounts {
    public record Entry(long id, String label, String status) {
        @Override
        public String toString() {
            return label;
        }
    }

    public static List<Entry> forUser(long userId) throws Exception {
        return collect(page -> UsersFetcher.events(userId, page));
    }

    interface AuditPage {
        com.fasterxml.jackson.databind.JsonNode load(int page) throws Exception;
    }

    static List<Entry> collect(AuditPage pages) throws Exception {
        Map<Long, String> states = new HashMap<>();
        List<Entry> result = new ArrayList<>();
        for (int page = 0; ; page++) {
            var events = pages.load(page);
            for (var event : events) {
                long id = event.path("entityId").asLong();
                String action = event.path("action").asText();
                if (id <= 0) continue;
                switch (action) {
                    case "ACCOUNT_CLOSED" -> states.putIfAbsent(id, "CLOSED");
                    case "ACCOUNT_FROZEN" -> states.putIfAbsent(id, "FROZEN");
                    case "ACCOUNT_ACTIVATED" -> states.putIfAbsent(id, "ACTIVE");
                    case "ACCOUNT_CREATED" -> {
                        String state = states.getOrDefault(id, "PENDING");
                        if (state.equals("CLOSED")) continue;
                        String currency = java.util.Arrays.stream(event.path("description").asText().split(" "))
                                .filter(word -> word.matches("EUR|USD|UAH")).findFirst()
                                .orElse(Language.text("Bank account"));
                        String date = event.path("createdAt").asText().replace('T', ' ').replace("Z", "");
                        result.add(new Entry(id, currency + " · " + Language.text(state) + " · " + date, state));
                    }
                }
            }
            if (events.size() < 100) return result;
        }
    }
}
