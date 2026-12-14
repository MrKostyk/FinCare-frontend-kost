package com.fincarefrontend.users;

import com.fincarefrontend.accounts.AccountDao;
import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.Language;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class AdminAccountService {

    private final AccountDao accountDao;
    private final UserDao userDao;
    private final Map<Long, Map<Long, Entry>> knownAccounts = new HashMap<>();

    public AdminAccountService(AccountDao accountDao, UserDao userDao) {
        this.accountDao = accountDao;
        this.userDao = userDao;
    }

    private static final Pattern CURRENCY = Pattern.compile("\\b(EUR|USD|UAH)\\b");

    public record Entry(long id, String label, String status, String number, String currency,
                        String balance, String opened) {

        Entry(long id, String label, String status) {
            this(id, label, status, "", "", "", "");
        }

        Entry withDetails(JsonNode account) {
            var amount = account.path("balance");
            String value = amount.isNumber() ? amount.decimalValue().toPlainString() : balance;
            return new Entry(id, label, account.path("status").asText(status),
                    account.path("accountNumber").asText(number), account.path("currency").asText(currency),
                    value, account.path("createdAt").asText(opened));
        }

        boolean canActivate() {
            return status.equals("PENDING") || status.equals("FROZEN");
        }

        @Override
        public String toString() {
            return label + " · " + Language.text(status);
        }
    }

    public List<Entry> forUser(long userId, boolean own) throws Exception {
        if (own) {
            return accountDao.load().stream()
                    .map(AdminAccountService::fromAccount)
                    .filter(entry -> !"CLOSED".equals(entry.status()))
                    .toList();
        }
        var entries = collect(page -> userDao.events(userId, page));
        var known = knownAccounts.getOrDefault(userId, Map.of());
        return entries.stream()
                .map(entry -> {
                    Entry details = known.get(entry.id());
                    if (details == null) return entry;
                    return new Entry(entry.id(), entry.label(), entry.status(),
                            details.number(), details.currency(), details.balance(), details.opened());
                })
                .toList();
    }

    static Entry fromAccount(JsonNode account) {
        String number = account.path("accountNumber").asText();
        String suffix = number.length() > 4 ? " · •••• " + number.substring(number.length() - 4) : "";
        return new Entry(account.path("id").asLong(), account.path("currency").asText() + suffix,
                account.path("status").asText()).withDetails(account);
    }

    Entry change(long owner, Entry entry, String action) throws Exception {
        String expected = expectedStatus(entry, action);
        JsonNode response = accountDao.change(entry.id(), action);
        Entry updated = verified(owner, entry, expected, response);
        knownAccounts.computeIfAbsent(owner, key -> new HashMap<>()).put(entry.id(), updated);
        return updated;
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
        return entry.withDetails(response);
    }

    interface AuditPage {
        JsonNode load(int page) throws Exception;
    }

    static List<Entry> collect(AuditPage pages) throws Exception {
        Map<Long, String> states = new LinkedHashMap<>();
        Map<Long, String> currencies = new HashMap<>();
        Map<Long, String> dates = new HashMap<>();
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
                if ("PENDING".equals(status)) {
                    var currency = CURRENCY.matcher(event.path("description").asText());
                    if (currency.find()) currencies.put(id, currency.group());
                    dates.put(id, event.path("createdAt").asText());
                }
            }
            if (events.size() < 100) break;
        }
        List<Entry> result = new ArrayList<>();
        states.forEach((id, state) -> {
            if ("CLOSED".equals(state)) return;
            String currency = currencies.getOrDefault(id, "");
            String date = dates.getOrDefault(id, "");
            String label = currency.isEmpty() ? Language.text("Bank account") : currency;
            if (!date.isEmpty()) label += " · " + date.replace('T', ' ');
            result.add(new Entry(id, label, state, "", currency, "", date));
        });
        result.sort(Comparator.comparing(Entry::canActivate).reversed());
        return result;
    }
}
