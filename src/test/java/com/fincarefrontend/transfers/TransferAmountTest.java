package com.fincarefrontend.transfers;

import com.fincarefrontend.Language;
import com.fincarefrontend.Session;
import com.fincarefrontend.accounts.Account;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TransferAmountTest {

    private final Session session = new Session();

    @BeforeEach
    void selectEurAccount() {
        session.account = new Account(10L, 1L, "FC1207771234567812345678",
                Account.Currency.EUR, new BigDecimal("100"), Account.Status.ACTIVE, null);
    }

    @AfterEach
    void clearAccount() {
        session.account = null;
    }

    @Test
    void outgoingTransferUsesSourceAmount() {
        var transfer = transfer(Transfer.Type.TRANSFER, 10L, 11L, "12.34", "13.33");
        assertEquals("12.34 EUR", TransferService.amount(transfer, session));
    }

    @Test
    void incomingTransferUsesDestinationAmount() {
        var transfer = transfer(Transfer.Type.TRANSFER, 11L, 10L, "100.00", "92.50");
        assertEquals("92.50 EUR", TransferService.amount(transfer, session));
    }

    @Test
    void depositUsesAccountCurrency() {
        var deposit = transfer(Transfer.Type.DEPOSIT, 1L, 10L, "50.00", "50.00");
        assertEquals("50.00 EUR", TransferService.amount(deposit, session));
    }

    @Test
    void depositCounterpartyIsTheBank() {
        var deposit = transfer(Transfer.Type.DEPOSIT, 1L, 10L, "50.00", "50.00");
        assertEquals(Language.text("Bank deposit"), TransferService.counterparty(deposit, session));
    }

    @Test
    void missingCreatedAtIsSafe() {
        var transfer = transfer(Transfer.Type.TRANSFER, 10L, 11L, "1.00", "1.00");
        assertNull(transfer.createdAt());
        assertEquals("—", TransferService.date(transfer));
    }

    private static Transfer transfer(Transfer.Type type, long sender, long recipient,
                                     String source, String destination) {
        return new Transfer(1L, type, sender, recipient, new BigDecimal(source),
                new BigDecimal(destination), null, Transfer.Status.COMPLETED,
                null, null, (Instant) null);
    }
}
