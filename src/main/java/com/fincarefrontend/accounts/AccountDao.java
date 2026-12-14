package com.fincarefrontend.accounts;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

public interface AccountDao {

    List<JsonNode> load() throws Exception;

    JsonNode findById(long id) throws Exception;

    String number(long id) throws Exception;

    JsonNode open(Object body) throws Exception;

    JsonNode change(long accountId, String action) throws Exception;
}
