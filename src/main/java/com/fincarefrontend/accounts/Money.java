package com.fincarefrontend.accounts;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class Money {
    public static String compact(BigDecimal amount) {
        NumberFormat format = amount.abs().compareTo(BigDecimal.valueOf(1000000)) >= 0
                ? NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT)
                : NumberFormat.getNumberInstance(Locale.US);
        format.setMaximumFractionDigits(2);
        return format.format(amount);
    }
}
