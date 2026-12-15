package com.fincarefrontend.accounts;

import java.math.BigDecimal;
import java.time.Instant;

public record Account(
        Long id,
        Long userId,
        String accountNumber,
        Currency currency,
        BigDecimal balance,
        Status status,
        Instant createdAt
) {

    public enum Currency {
        EUR,
        USD,
        UAH
    }

    public enum Status {
        ACTIVE,
        FROZEN,
        CLOSED,
        PENDING
    }

    public String maskedNumber() {
        String number = accountNumber == null ? "" : accountNumber;
        return number.length() > 4 ? " · •••• " + number.substring(number.length() - 4) : "";
    }

    public String label() {
        return (currency == null ? "" : currency.name()) + maskedNumber();
    }
}
