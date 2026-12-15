package com.fincarefrontend.transfers;

import com.fincarefrontend.beneficiaries.BeneficiaryService;
import com.fincarefrontend.beneficiaries.RecipientNumbers;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipientTest {

    @Test
    void normalizesPastedAccountNumber() {
        assertEquals("FC1207771234567812345678",
                BeneficiaryService.normalize(" fc12 0777 12345678 12345678 "));
    }

    @Test
    void knownNumbersBelongToOneSession() {
        var book = new RecipientNumbers();
        book.remember(10, "FC1207771234567812345678");
        book.remember(10, "");
        assertEquals("FC1207771234567812345678", book.number(10));
        assertEquals("", new RecipientNumbers().number(10));
    }

    @Test
    void clearingASessionForgetsRecipientNumbers() {
        var book = new RecipientNumbers();
        book.remember(21, "FC1207771234567812345678");
        book.clear();
        assertEquals("", book.number(21));
    }
}
