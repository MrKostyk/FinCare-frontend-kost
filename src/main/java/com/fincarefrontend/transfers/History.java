package com.fincarefrontend.transfers;

import com.fincarefrontend.Language;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.fincarefrontend.FinCareApp.*;

public class History {
    @FXML
    private TableView<JsonNode> table;
    @FXML
    private TableColumn<JsonNode, String> date, amount, name;
    @FXML
    private Label caption;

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

    @FXML
    private void initialize() {
        caption.setText(account == null ? Language.text("Open an account to see transactions.") : account.path("accountNumber").asText());
        date.setCellValueFactory(c -> new ReadOnlyStringWrapper(date(c.getValue())));
        amount.setCellValueFactory(c -> new ReadOnlyStringWrapper(amount(c.getValue())));
        name.setCellValueFactory(c -> new ReadOnlyStringWrapper(counterparty(c.getValue())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getItems().setAll(sorted());
        table.setPlaceholder(new Label(Language.text("No transactions yet")));
        table.setRowFactory(v -> {
            var row = new TableRow<JsonNode>();
            row.setOnMouseClicked(e -> {
                if (!row.isEmpty() && e.getClickCount() == 1) open(row.getItem());
            });
            return row;
        });
    }

    @FXML
    private void details() {
        var selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) open(selected);
    }

    public static void open(JsonNode t) {
        dialog("TransferDetails", c -> ((Details) c).show(t));
    }
}
