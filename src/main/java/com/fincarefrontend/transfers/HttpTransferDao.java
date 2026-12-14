package com.fincarefrontend.transfers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.api.BankApi;

import java.util.List;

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
}
