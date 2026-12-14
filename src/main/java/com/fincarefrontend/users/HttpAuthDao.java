package com.fincarefrontend.users;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.api.BankApi;

public final class HttpAuthDao implements AuthDao {

    private final BankApi api;

    public HttpAuthDao(BankApi api) {
        this.api = api;
    }

    @Override
    public JsonNode login(Object body) throws Exception {
        return api.request("POST", "auth/login", body);
    }

    @Override
    public JsonNode register(Object body) throws Exception {
        return api.request("POST", "auth/register", body);
    }
}
