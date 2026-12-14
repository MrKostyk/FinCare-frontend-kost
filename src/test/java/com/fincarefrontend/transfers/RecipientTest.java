package com.fincarefrontend.transfers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipientTest {
    @Test
    void normalizesPastedAccountNumber() {
        assertEquals("FC1207771234567812345678", SaveRecipientController.normalize(" fc12 0777 12345678 12345678 "));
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
    void loadsOnlyNumbersPresentInResponse() throws Exception {
        var saved = new ObjectMapper().createArrayNode();
        saved.addObject().put("targetAccountId", 21).put("accountNumber", "FC1207771234567812345678");
        saved.addObject().put("targetAccountId", 22).put("nickname", "No number");
        var book = new RecipientNumbers();
        book.load(com.fincarefrontend.api.BankApi.rows(saved));
        assertEquals("FC1207771234567812345678", book.number(21));
        assertEquals("", book.number(22));
    }
}
