package com.fincarefrontend.api;

import com.fasterxml.jackson.databind.JsonNode;

import static com.fincarefrontend.FinCareApp.api;

public final class UsersFetcher {

    public static JsonNode profile() throws Exception {
        return api.get("users/me");
    }

    public static JsonNode update(java.util.Map<String, String> changes) throws Exception {
        return api.request("PUT", "users/me", changes);
    }

    public static JsonNode all() throws Exception {
        return api.get("users");
    }

    public static JsonNode change(long userId, String action) throws Exception {
        return api.request("PATCH", "users/" + userId + "/" + action, null);
    }

    public static JsonNode events(long userId, int page) throws Exception {
        return api.get("audits/user/" + userId + "?size=100&page=" + page);
    }
}
