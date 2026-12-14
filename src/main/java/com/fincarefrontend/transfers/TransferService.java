package com.fincarefrontend.transfers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.Language;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

import static com.fincarefrontend.FinCareApp.*;

public final class TransferService {

    private TransferService() {
    }

    public static Instant createdAt(JsonNode t) {
        String value = t.path("createdAt").asText("");
        if (value.isBlank()) return null;
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException error) {
            return null;
        }
    }

    public static List<JsonNode> sorted() {
        return transfers.stream().sorted(Comparator.comparing((JsonNode t) -> {
            Instant created = createdAt(t);
            return created == null ? Instant.EPOCH : created;
        }).reversed()).toList();
    }

    public static String date(JsonNode t) {
        Instant created = createdAt(t);
        if (created == null) return "—";
        return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault()).format(created);
    }

    public static String counterparty(JsonNode t) {
        long sender = t.path("senderAccountId").asLong();
        long other = sender == account.path("id").asLong() ? t.path("recipientAccountId").asLong() : sender;
        for (var a : accounts) if (a.path("id").asLong() == other) return fullName();
        for (var b : recipients) if (b.path("targetAccountId").asLong() == other) return b.path("nickname").asText();
        return t.path("type").asText().equals("DEPOSIT") ? Language.text("Bank deposit") : Language.text("Unsaved counterparty");
    }

    public static String amount(JsonNode t) {
        if (account == null) return "—";
        long selected = account.path("id").asLong();
        long sender = t.path("senderAccountId").asLong();
        long recipient = t.path("recipientAccountId").asLong();
        boolean incoming = recipient == selected && sender != selected;
        var amount = incoming ? t.path("destinationAmount") : t.path("sourceAmount");
        if (!amount.isNumber()) return "—";
        var value = amount.decimalValue().stripTrailingZeros();
        String formatted = value.setScale(Math.max(2, value.scale())).toPlainString();
        return (formatted + " " + account.path("currency").asText()).strip();
    }
}
