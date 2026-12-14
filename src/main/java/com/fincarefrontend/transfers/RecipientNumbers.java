package com.fincarefrontend.transfers;

import com.fincarefrontend.Factory;
import com.fincarefrontend.accounts.AccountDao;
import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.api.BankApi;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RecipientNumbers {

    private final AccountDao accountDao = Factory.INSTANCE.getAccountDao();

    private final Map<Long, String> numbers = new ConcurrentHashMap<>();

    public void remember(long id, String number) {
        if (id > 0 && !number.isBlank()) numbers.put(id, number);
    }

    String number(long id) {
        return numbers.getOrDefault(id, "");
    }

    void load(List<JsonNode> saved) {
        for (var item : saved) {
            long id = item.path("targetAccountId").asLong();
            remember(id, item.path("accountNumber").asText(""));
            if (id <= 0 || numbers.containsKey(id)) continue;
            try {
                numbers.putIfAbsent(id, accountDao.number(id));
            } catch (BankApi.Failure error) {
                // Some servers restrict account details to the owner.
                if (error.status != 400 && error.status != 403 && error.status != 404) return;
                numbers.putIfAbsent(id, "");
            } catch (Exception unavailable) {
                return;
            }
        }
    }
}
