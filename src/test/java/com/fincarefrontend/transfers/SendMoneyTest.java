package com.fincarefrontend.transfers;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SendMoneyTest {
    @Test
    void acceptsBothSeparators() {
        assertEquals(new BigDecimal("10.50"), SendMoneyController.parseAmount(" 10,50 "));
        assertEquals(new BigDecimal("10.50"), SendMoneyController.parseAmount("10.50"));
    }

    @Test
    void rejectsInvalidAmounts() {
        for (String value : new String[]{"", "0", "-1", "1.999", "1e10", "0,00"}) {
            assertThrows(IllegalArgumentException.class, () -> SendMoneyController.parseAmount(value));
        }
    }
}
