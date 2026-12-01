package com.fincarefrontend;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardModel {
    private final Account account;
    private final List<Transfer> transfers;
    public DashboardModel(Account account, List<Transfer> transfers) { this.account = account; this.transfers = transfers; }
    public List<Transfer> recent() {
        List<Transfer> result = new ArrayList<>();
        if (account != null) {
            for (Transfer t : transfers) {
                if (t.getSenderAccountId() == account.getId() || t.getRecipientAccountId() == account.getId()) result.add(t);
            }
        }
        // The API is not required to return transfers in chronological order.
        result.sort((a, b) -> date(b).compareTo(date(a)));
        while (result.size() > 7) result.remove(result.size() - 1);
        return result;
    }
    private String date(Transfer transfer) { return transfer.getCreatedAt() == null ? "" : transfer.getCreatedAt(); }
    public Map<Long, BigDecimal> outgoing(boolean thisMonth) {
        Map<Long, BigDecimal> result = new LinkedHashMap<>();
        if (account == null) return result;
        for (Transfer t : transfers) {
            if (t.getSenderAccountId() != account.getId() || !"COMPLETED".equals(t.getStatus()) || t.getSourceAmount() == null || t.getSourceAmount().signum() <= 0) continue;
            if (thisMonth && !date(t).startsWith(YearMonth.now().toString())) continue;
            long id = t.getRecipientAccountId();
            result.put(id, result.getOrDefault(id, BigDecimal.ZERO).add(t.getSourceAmount()));
        }
        return result;
    }
}
