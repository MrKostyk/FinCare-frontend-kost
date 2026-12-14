package com.fincarefrontend.users;

import com.fasterxml.jackson.databind.JsonNode;

public interface UserDao {

    JsonNode profile() throws Exception;

    JsonNode update(java.util.Map<String, String> changes) throws Exception;

    JsonNode all() throws Exception;

    JsonNode change(long userId, String action) throws Exception;

    JsonNode events(long userId, int page) throws Exception;
}
