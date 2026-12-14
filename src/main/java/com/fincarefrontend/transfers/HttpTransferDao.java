package com.fincarefrontend.transfers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.api.BankApi;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static com.fincarefrontend.api.BankApi.rows;

public final class HttpTransferDao implements TransferDao {

    private final BankApi api;

    public HttpTransferDao(BankApi api) {
        this.api = api;
    }

    @Override
    public List<JsonNode> load(long accountId) throws Exception {
        return rows(api.get("transfers/account/" + accountId));
    }

    @Override
    public JsonNode send(Object body) throws Exception {
        return api.request("POST", "transfers", body);
    }

    @Override
    public JsonNode deposit(long accountId, BigDecimal amount, long adminAccountId) throws Exception {
        return api.request("POST", "transfers/deposit?adminAccountId=" + adminAccountId,
                Map.of("recipientAccountId", accountId, "amount", amount));
    }
}
