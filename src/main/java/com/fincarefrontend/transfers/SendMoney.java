package com.fincarefrontend.transfers;

import com.fincarefrontend.api.HistoryFetcher;
import com.fincarefrontend.Language;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.*;

import static com.fincarefrontend.FinCareApp.*;

public class SendMoney {
    private record Choice(long id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    @FXML
    private Label source, message;
    @FXML
    private ComboBox<Choice> recipient;
    @FXML
    private TextField amount, reference;

    @FXML
    private void initialize() {
        source.setText(Language.text("From ") + account.path("accountNumber").asText() + " · " + account.path("currency").asText());
        for (var b : recipients)
            recipient.getItems().add(new Choice(b.path("targetAccountId").asLong(),
                    b.path("nickname").asText() + " · " + b.path("currency").asText()));
        for (var a : accounts) {
            if (!a.equals(account) && a.path("status").asText().equals("ACTIVE"))
                recipient.getItems().add(new Choice(a.path("id").asLong(), fullName() + " · " + a.path("currency").asText() + " · " + a.path("accountNumber").asText()));
        }
        if (recipient.getItems().isEmpty()) {
            message.setText(Language.text("Choose a saved recipient or another active account."));
        }
    }

    static BigDecimal parseAmount(String input) {
        String normalized = input.strip().replace(',', '.');
        if (!normalized.matches("[0-9]+([.][0-9]{1,2})?")) throw new IllegalArgumentException();
        BigDecimal value = new BigDecimal(normalized);
        if (value.signum() <= 0) throw new IllegalArgumentException();
        return value;
    }

    @FXML
    private void send() {
        if (recipient.getValue() == null) {
            message.setText(Language.text("Choose a saved recipient or another active account."));
            return;
        }
        long id = recipient.getValue().id();
        BigDecimal value;
        try {
            value = parseAmount(amount.getText());
            if (value.signum() <= 0 || id <= 0 || id == account.path("id").asLong())
                throw new IllegalArgumentException();
        } catch (IllegalArgumentException e) {
            message.setText(Language.text("Enter a positive amount with up to two decimals."));
            return;
        }
        var confirm = new Alert(Alert.AlertType.CONFIRMATION, value.toPlainString() + " "
                + account.path("currency").asText() + " → " + recipient.getValue().label());
        confirm.initOwner(amount.getScene().getWindow());
        confirm.setHeaderText(Language.text("Send money"));
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        var body = Map.of("senderAccountId", account.path("id").asLong(), "recipientAccountId", id, "sourceAmount", value, "referenceMessage", reference.getText());
        run(amount, () -> HistoryFetcher.send(body), response -> {
            ((Stage) amount.getScene().getWindow()).close();
            workspace.refresh("Home");
        });
    }
}