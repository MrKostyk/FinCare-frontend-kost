package com.fincarefrontend.audits;

import com.fincarefrontend.api.BankApi;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class AuditService {

    private final BankApi api;

    public AuditService(BankApi api) {
        this.api = api;
    }

    public List<Audit> all(int page) throws Exception {
        return api.getList("audits?size=100&page=" + page, Audit.class);
    }

    public List<Audit> events(long userId, int page) throws Exception {
        return api.getList("audits/user/" + userId + "?size=100&page=" + page, Audit.class);
    }

    public static String date(Audit audit) {
        Instant created = audit.createdAt();

        if (created == null)
            return "—";

        return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                .withZone(ZoneId.systemDefault())
                .format(created);
    }
}
