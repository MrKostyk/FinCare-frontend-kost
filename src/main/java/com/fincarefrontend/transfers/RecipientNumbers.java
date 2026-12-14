package com.fincarefrontend.transfers;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RecipientNumbers {

    private final Map<Long, String> numbers = new ConcurrentHashMap<>();

    public void remember(long id, String number) {
        if (id > 0 && !number.isBlank()) numbers.put(id, number);
    }

    String number(long id) {
        return numbers.getOrDefault(id, "");
    }

    void load(List<JsonNode> saved) {
        for (var item : saved) {
            remember(item.path("targetAccountId").asLong(), item.path("accountNumber").asText(""));
        }
    }
}
