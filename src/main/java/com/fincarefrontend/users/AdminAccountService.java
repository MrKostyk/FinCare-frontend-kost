package com.fincarefrontend.users;

import com.fincarefrontend.Language;
import com.fincarefrontend.accounts.Account;
import com.fincarefrontend.accounts.AccountService;
import com.fincarefrontend.audits.Audit;
import com.fincarefrontend.audits.AuditService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class AdminAccountService {

    private final AccountService accountService;
    private final AuditService auditService;
    private final Map<Long, Map<Long, Entry>> knownAccounts = new HashMap<>();

    public AdminAccountService(AccountService accountService, AuditService auditService) {
        this.accountService = accountService;
        this.auditService = auditService;
    }

    private static final Pattern CURRENCY = Pattern.compile("\\b(EUR|USD|UAH)\\b");

    public record Entry(long id, String label, Account.Status status, String number, String currency,
                        String balance, String opened) {

        Entry(long id, String label, Account.Status status) {
            this(id, label, status, "", "", "", "");
        }

        Entry withDetails(Account account) {
            String value = account.balance() == null ? balance : account.balance().toPlainString();
            return new Entry(id, label, account.status() == null ? status : account.status(),
                    account.accountNumber() == null ? number : account.accountNumber(),
                    account.currency() == null ? currency : account.currency().name(),
                    value, account.createdAt() == null ? opened : account.createdAt().toString());
        }

        boolean canActivate() {
            return status == Account.Status.PENDING || status == Account.Status.FROZEN;
        }

        @Override
        public String toString() {
            return label + " · " + Language.text(status == null ? "" : status.name());
        }
    }

    public List<Entry> forUser(long userId, boolean own) throws Exception {
        if (own) {
            return accountService.load().stream()
                    .map(AdminAccountService::fromAccount)
                    .filter(entry -> entry.status() != Account.Status.CLOSED)
                    .toList();
        }

        var entries = collect(page -> auditService.events(userId, page));
        var known = knownAccounts.getOrDefault(userId, Map.of());

        return entries.stream()
                .map(entry -> {
                    Entry details = known.get(entry.id());
                    if (details == null)
                        return entry;

                    return new Entry(entry.id(), entry.label(), entry.status(),
                            details.number(), details.currency(), details.balance(), details.opened());
                })
                .toList();
    }

    static Entry fromAccount(Account account) {
        return new Entry(account.id(), account.label(), account.status()).withDetails(account);
    }

    Entry change(long owner, Entry entry, String action) throws Exception {
        String expected = expectedStatus(entry, action);
        Account response = switch (action) {
            case "activate" -> accountService.activate(entry.id());
            case "freeze" -> accountService.freeze(entry.id());
            default -> throw new IllegalArgumentException("Invalid account transition");
        };
        Entry updated = verified(owner, entry, expected, response);

        knownAccounts.computeIfAbsent(owner, key -> new HashMap<>()).put(entry.id(), updated);

        return updated;
    }

    static String expectedStatus(Entry entry, String action) {
        if (entry.canActivate() && "activate".equals(action))
            return "ACTIVE";

        if (entry.status() == Account.Status.ACTIVE && "freeze".equals(action))
            return "FROZEN";

        throw new IllegalArgumentException("Invalid account transition");
    }

    static Entry verified(long owner, Entry entry, String expected, Account response) {
        if (response.id() == null || response.id() != entry.id()
                || response.userId() == null || response.userId() != owner
                || response.status() == null || !expected.equals(response.status().name())) {
            throw new IllegalStateException("Account change was not confirmed");
        }

        return entry.withDetails(response);
    }

    interface AuditPage {
        List<Audit> load(int page) throws Exception;
    }

    static List<Entry> collect(AuditPage pages) throws Exception {
        Map<Long, Account.Status> states = new LinkedHashMap<>();
        Map<Long, String> currencies = new HashMap<>();
        Map<Long, String> dates = new HashMap<>();

        for (int page = 0; ; page++) {
            var events = pages.load(page);

            for (Audit event : events) {
                long id = event.entityId() == null ? 0 : event.entityId();

                if (id <= 0 || !"ACCOUNT".equals(event.entityType() == null ? "ACCOUNT" : event.entityType()))
                    continue;

                Account.Status status = switch (event.action() == null ? "" : event.action()) {
                    case "ACCOUNT_CLOSED" -> Account.Status.CLOSED;
                    case "ACCOUNT_FROZEN" -> Account.Status.FROZEN;
                    case "ACCOUNT_ACTIVATED" -> Account.Status.ACTIVE;
                    case "ACCOUNT_CREATED" -> Account.Status.PENDING;
                    default -> null;
                };

                if (status == null)
                    continue;

                states.putIfAbsent(id, status);

                if (status == Account.Status.PENDING) {
                    var currency = CURRENCY.matcher(event.description() == null ? "" : event.description());
                    if (currency.find())
                        currencies.put(id, currency.group());

                    if (event.createdAt() != null)
                        dates.put(id, event.createdAt().toString());
                }
            }
            if (events.size() < 100)
                break;
        }
        List<Entry> result = new ArrayList<>();

        states.forEach((id, state) -> {
            if (state == Account.Status.CLOSED)
                return;

            String currency = currencies.getOrDefault(id, "");
            String date = dates.getOrDefault(id, "");
            String label = currency.isEmpty() ? Language.text("Bank account") : currency;

            if (!date.isEmpty())
                label += " · " + date.replace('T', ' ');

            result.add(new Entry(id, label, state, "", currency, "", date));
        });

        result.sort(Comparator.comparing(Entry::canActivate).reversed());
        return result;
    }
}
