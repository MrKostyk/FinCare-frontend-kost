package com.fincarefrontend.beneficiaries;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.api.BankApi;

import java.util.List;

import static com.fincarefrontend.api.BankApi.rows;

public final class HttpBeneficiaryDao implements BeneficiaryDao {

    private final BankApi api;

    public HttpBeneficiaryDao(BankApi api) {
        this.api = api;
    }

    @Override
    public List<JsonNode> load() throws Exception {
        return rows(api.get("beneficiaries"));
    }

    @Override
    public JsonNode save(String number, String nickname) throws Exception {
        return api.request("POST", "beneficiaries",
                java.util.Map.of("accountNumber", number, "nickname", nickname));
    }
}
