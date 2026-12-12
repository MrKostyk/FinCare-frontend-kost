package com.fincarefrontend.api;

import com.fasterxml.jackson.databind.JsonNode;

import static com.fincarefrontend.FinCareApp.api;

public final class AuthFetcher {

    public static JsonNode login(Object body) throws Exception {
        return api.request("POST", "auth/login", body);
    }

    public static JsonNode register(Object body) throws Exception {
        return api.request("POST", "auth/register", body);
    }
}
