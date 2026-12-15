package com.fincarefrontend.beneficiaries;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RecipientNumbers {

    private final Map<Long, String> numbers = new ConcurrentHashMap<>();

    public void remember(long id, String number) {
        if (id > 0 && number != null && !number.isBlank()) numbers.put(id, number);
    }

    public String number(long id) {
        return numbers.getOrDefault(id, "");
    }

    public void clear() {
        numbers.clear();
    }
}
