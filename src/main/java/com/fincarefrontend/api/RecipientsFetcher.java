package com.fincarefrontend.api;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

import static com.fincarefrontend.FinCareApp.api;
import static com.fincarefrontend.Workspace.rows;

public final class RecipientsFetcher {
    public static List<JsonNode> load() throws Exception {
        return rows(api.get("beneficiaries"));
    }

    public static JsonNode save(String number, String nickname) throws Exception {
        return api.request("POST", "beneficiaries",
                java.util.Map.of("accountNumber", number, "nickname", nickname));
    }
}
