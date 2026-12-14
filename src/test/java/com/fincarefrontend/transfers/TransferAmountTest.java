package com.fincarefrontend.transfers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fincarefrontend.FinCareApp;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransferAmountTest {

    private final ObjectMapper json = new ObjectMapper();

    @BeforeEach
    void selectEurAccount() throws Exception {
        FinCareApp.account = json.readTree("{\"id\":10,\"currency\":\"EUR\",\"balance\":100,\"status\":\"ACTIVE\",\"accountNumber\":\"FC1207771234567812345678\"}");
    }

    @AfterEach
    void clearAccount() {
        FinCareApp.account = null;
    }

    @Test
    void outgoingTransferUsesSourceAmount() throws Exception {
        var transfer = json.createObjectNode()
                .put("senderAccountId", 10).put("recipientAccountId", 11)
                .put("sourceAmount", new java.math.BigDecimal("12.34"))
                .put("destinationAmount", new java.math.BigDecimal("13.33"));
        assertEquals("12.34 EUR", TransferService.amount(transfer));
    }

    @Test
    void incomingTransferUsesDestinationAmount() throws Exception {
        var transfer = json.createObjectNode()
                .put("senderAccountId", 11).put("recipientAccountId", 10)
                .put("sourceAmount", new java.math.BigDecimal("100.00"))
                .put("destinationAmount", new java.math.BigDecimal("92.50"));
        assertEquals("92.50 EUR", TransferService.amount(transfer));
    }

    @Test
    void depositUsesAccountCurrency() throws Exception {
        var deposit = json.createObjectNode()
                .put("type", "DEPOSIT").put("senderAccountId", 1).put("recipientAccountId", 10)
                .put("sourceAmount", new java.math.BigDecimal("50.00"))
                .put("destinationAmount", new java.math.BigDecimal("50.00"));
        assertEquals("50.00 EUR", TransferService.amount(deposit));
    }

    @Test
    void missingCreatedAtIsSafe() throws Exception {
        var transfer = json.createObjectNode().put("id", 1);
        assertNull(TransferService.createdAt(transfer));
        assertEquals("—", TransferService.date(transfer));
    }
}
