package com.fincarefrontend.transfers;

import com.fasterxml.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.util.List;

public interface TransferDao {

    List<JsonNode> load(long accountId) throws Exception;

    JsonNode send(Object body) throws Exception;

    JsonNode deposit(long accountId, BigDecimal amount, long adminAccountId) throws Exception;
}
