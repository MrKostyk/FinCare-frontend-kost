package com.fincarefrontend.users;

import com.fasterxml.jackson.databind.JsonNode;

public interface AuthDao {

    JsonNode login(Object body) throws Exception;

    JsonNode register(Object body) throws Exception;
}
