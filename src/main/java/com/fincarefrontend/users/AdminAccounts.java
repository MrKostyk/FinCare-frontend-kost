package com.fincarefrontend.users;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.Language;
import com.fincarefrontend.api.AccountsFetcher;
import com.fincarefrontend.api.UsersFetcher;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class AdminAccounts {
    private static final Pattern CURRENCY = Pattern.compile("\\b(EUR|USD|UAH)\\b");

    public record Entry(long id, String label, String status) {
        boolean canActivate() {
            return status.equals("PENDING") || status.equals("FROZEN");
        }

        @Override
        public String toString() {
            return label + " · " + Language.text(status);
        }
    }

    public static List<Entry> forUser(long userId) throws Exception {
        return collect(page -> UsersFetcher.events(userId, page));
    }

    static Entry fromAccount(JsonNode account) {
        String number = account.path("accountNumber").asText();
        String suffix = number.length() > 4 ? " · •••• " + number.substring(number.length() - 4) : "";
        return new Entry(account.path("id").asLong(), account.path("currency").asText() + suffix,
                account.path("status").asText());
    }

    static Entry change(long owner, Entry entry, String action) throws Exception {
        String expected = expectedStatus(entry, action);
        JsonNode response = AccountsFetcher.change(entry.id(), action);
        return verified(owner, entry, expected, response);
    }

    static String expectedStatus(Entry entry, String action) {
        if (entry.canActivate() && "activate".equals(action)) return "ACTIVE";
        if ("ACTIVE".equals(entry.status()) && "freeze".equals(action)) return "FROZEN";
        throw new IllegalArgumentException("Invalid account transition");
    }

    static Entry verified(long owner, Entry entry, String expected, JsonNode response) {
        if (response.path("id").asLong() != entry.id() || response.path("userId").asLong() != owner
                || !expected.equals(response.path("status").asText())) {
            throw new IllegalStateException("Account change was not confirmed");
        }
        return new Entry(entry.id(), entry.label(), expected);
    }

    interface AuditPage {
        JsonNode load(int page) throws Exception;
    }

    static List<Entry> collect(AuditPage pages) throws Exception {
        Map<Long, String> states = new LinkedHashMap<>();
        Map<Long, String> labels = new HashMap<>();
        for (int page = 0; ; page++) {
            var events = pages.load(page);
            if (!events.isArray()) throw new IllegalStateException("Invalid audit response");
            for (var event : events) {
                long id = event.path("entityId").asLong();
                if (id <= 0 || !"ACCOUNT".equals(event.path("entityType").asText("ACCOUNT"))) continue;
                String status = switch (event.path("action").asText()) {
                    case "ACCOUNT_CLOSED" -> "CLOSED";
                    case "ACCOUNT_FROZEN" -> "FROZEN";
                    case "ACCOUNT_ACTIVATED" -> "ACTIVE";
                    case "ACCOUNT_CREATED" -> "PENDING";
                    default -> null;
                };
                if (status == null) continue;
                // Events arrive newest first. Seeded accounts may have no creation event.
                states.putIfAbsent(id, status);
                if ("PENDING".equals(status) || !labels.containsKey(id)) {
                    var currency = CURRENCY.matcher(event.path("description").asText());
                    String title = currency.find() ? currency.group() : Language.text("Bank account");
                    String date = event.path("createdAt").asText().replace('T', ' ');
                    labels.put(id, date.isBlank() ? title : title + " · " + date);
                }
            }
            if (events.size() < 100) break;
        }
        List<Entry> result = new ArrayList<>();
        states.forEach((id, state) -> {
            if (!"CLOSED".equals(state)) result.add(new Entry(id, labels.get(id), state));
        });
        result.sort(Comparator.comparing(Entry::canActivate).reversed());
        return result;
    }
}
