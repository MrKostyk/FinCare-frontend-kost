package com.fincarefrontend.transfers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.Language;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

import static com.fincarefrontend.FinCareApp.*;

public final class TransferService {

    private TransferService() {
    }

    public static List<JsonNode> sorted() {
        return transfers.stream().sorted(Comparator.comparing((JsonNode t) -> Instant.parse(t.path("createdAt").asText())).reversed()).toList();
    }

    public static String date(JsonNode t) {
        return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault()).format(Instant.parse(t.path("createdAt").asText()));
    }

    public static String counterparty(JsonNode t) {
        long sender = t.path("senderAccountId").asLong();
        long other = sender == account.path("id").asLong() ? t.path("recipientAccountId").asLong() : sender;
        for (var a : accounts) if (a.path("id").asLong() == other) return fullName();
        for (var b : recipients) if (b.path("targetAccountId").asLong() == other) return b.path("nickname").asText();
        return t.path("type").asText().equals("DEPOSIT") ? Language.text("Bank deposit") : Language.text("Unsaved counterparty");
    }

    public static String amount(JsonNode t) {
        long sender = t.path("senderAccountId").asLong();
        String currency = "";
        for (var a : accounts) if (a.path("id").asLong() == sender) currency = a.path("currency").asText();
        for (var b : recipients)
            if (b.path("targetAccountId").asLong() == sender) currency = b.path("currency").asText();
        var amount = t.path("sourceAmount");
        if (!amount.isNumber()) return "—";
        var value = amount.decimalValue().stripTrailingZeros();
        String formatted = value.setScale(Math.max(2, value.scale())).toPlainString();
        return (formatted + " " + currency).strip();
    }
}
