package com.fincarefrontend.accounts;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.api.BankApi;

import java.util.List;

import static com.fincarefrontend.api.BankApi.rows;

public final class HttpAccountDao implements AccountDao {

    private final BankApi api;

    public HttpAccountDao(BankApi api) {
        this.api = api;
    }

    @Override
    public List<JsonNode> load() throws Exception {
        return rows(api.get("accounts"));
    }

    @Override
    public JsonNode findById(long id) throws Exception {
        return api.get("accounts/" + id);
    }

    @Override
    public String number(long id) throws Exception {
        var account = findById(id);
        return account.path("id").asLong() == id ? account.path("accountNumber").asText("") : "";
    }

    @Override
    public JsonNode open(Object body) throws Exception {
        return api.request("POST", "accounts", body);
    }

    @Override
    public JsonNode change(long accountId, String action) throws Exception {
        return api.request("PATCH", "accounts/" + accountId + "/" + action, null);
    }
}
