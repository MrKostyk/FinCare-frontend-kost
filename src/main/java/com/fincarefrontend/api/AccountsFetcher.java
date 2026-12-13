package com.fincarefrontend.api;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

import static com.fincarefrontend.FinCareApp.api;
import static com.fincarefrontend.Workspace.rows;

public final class AccountsFetcher {
    public static List<JsonNode> load() throws Exception {
        return rows(api.get("accounts"));
    }

    public static String number(long id) throws Exception {
        var account = api.get("accounts/" + id);
        return account.path("id").asLong() == id ? account.path("accountNumber").asText("") : "";
    }

    public static JsonNode open(Object body) throws Exception {
        return api.request("POST", "accounts", body);
    }

    public static JsonNode change(long accountId, String action) throws Exception {
        return api.request("PATCH", "accounts/" + accountId + "/" + action, null);
    }
}
