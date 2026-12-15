package com.fincarefrontend.accounts;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class Money {
    public static BigDecimal parseAmount(String input) {
        if (input == null)
            throw new IllegalArgumentException();

        String normalized = input.strip().replace(',', '.');

        if (!normalized.matches("[0-9]+([.][0-9]{1,2})?"))
            throw new IllegalArgumentException();

        BigDecimal value = new BigDecimal(normalized);

        if (value.signum() <= 0)
            throw new IllegalArgumentException();

        return value;
    }

    public static String compact(BigDecimal amount) {
        NumberFormat format = amount.abs().compareTo(BigDecimal.valueOf(1000000)) >= 0
                ? NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT)
                : NumberFormat.getNumberInstance(Locale.US);
        format.setMaximumFractionDigits(2);
        return format.format(amount);
    }
}
