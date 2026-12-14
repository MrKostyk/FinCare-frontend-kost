package com.fincarefrontend.beneficiaries;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

public interface BeneficiaryDao {

    List<JsonNode> load() throws Exception;

    JsonNode save(String number, String nickname) throws Exception;
}
