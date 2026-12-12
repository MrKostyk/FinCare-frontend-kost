package com.fincarefrontend.api;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

import static com.fincarefrontend.FinCareApp.api;
import static com.fincarefrontend.Workspace.rows;

public final class HistoryFetcher {
    public static List<JsonNode> load(long accountId) throws Exception {
        return rows(api.get("transfers/account/" + accountId));
    }

    public static JsonNode send(Object body) throws Exception {
        return api.request("POST", "transfers", body);
    }
}
