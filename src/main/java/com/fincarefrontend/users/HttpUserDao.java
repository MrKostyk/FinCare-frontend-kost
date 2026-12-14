package com.fincarefrontend.users;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.api.BankApi;

public final class HttpUserDao implements UserDao {

    private final BankApi api;

    public HttpUserDao(BankApi api) {
        this.api = api;
    }

    @Override
    public JsonNode profile() throws Exception {
        return api.get("users/me");
    }

    @Override
    public JsonNode update(java.util.Map<String, String> changes) throws Exception {
        return api.request("PUT", "users/me", changes);
    }

    @Override
    public JsonNode all() throws Exception {
        return api.get("users");
    }

    @Override
    public JsonNode change(long userId, String action) throws Exception {
        return api.request("PATCH", "users/" + userId + "/" + action, null);
    }

    @Override
    public JsonNode events(long userId, int page) throws Exception {
        return api.get("audits/user/" + userId + "?size=100&page=" + page);
    }
}
