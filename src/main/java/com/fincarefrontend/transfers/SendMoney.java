package com.fincarefrontend.transfers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.util.*;
import static com.fincarefrontend.FinCareApp.*;

public class SendMoney {
    private record Choice(long id, String label) {
        @Override public String toString() { return label; }
    }

    @FXML private Label source, message;
    @FXML private ComboBox<Choice> recipient;
    @FXML private TextField target, amount, reference, nickname;

    @FXML private void initialize() {
        source.setText("From " + account.path("accountNumber").asText() + " · " + account.path("currency").asText());
        recipient.getItems().add(new Choice(0, "New recipient"));
        for (var b : recipients) recipient.getItems().add(new Choice(b.path("targetAccountId").asLong(),
            b.path("nickname").asText() + " · " + b.path("currency").asText()));
        for (var a : accounts) {
            if (!a.equals(account) && a.path("status").asText().equals("ACTIVE"))
                recipient.getItems().add(new Choice(a.path("id").asLong(), fullName() + " · " + a.path("currency").asText() + " · " + a.path("accountNumber").asText()));
        }
        recipient.setOnAction(e -> {
            boolean known = recipient.getValue().id() != 0;
            target.setDisable(known);
            nickname.setDisable(known);
        });
        recipient.getSelectionModel().selectFirst();
    }

    @FXML private void send() {
        long id = recipient.getValue().id();
        BigDecimal value;
        try {
            if (id == 0) {
                String input = target.getText().replaceAll("\\s+", "");
                var own = accounts.stream().filter(a -> a.path("accountNumber").asText().equalsIgnoreCase(input)).findFirst();
                id = own.isPresent() ? own.get().path("id").asLong() : Long.parseLong(input);
            }
            value = new BigDecimal(amount.getText().strip().replace(',', '.'));
            if (value.signum() <= 0 || id <= 0 || id == account.path("id").asLong()) throw new IllegalArgumentException();
        } catch (IllegalArgumentException e) {
            message.setText("Enter a positive amount and a different recipient account. For an external account, enter its numeric ID.");
            return;
        }
        final long destination = id;
        var body = Map.of("senderAccountId", account.path("id").asLong(), "recipientAccountId", id, "sourceAmount", value, "referenceMessage", reference.getText());
        boolean known = accounts.stream().anyMatch(a -> a.path("id").asLong() == destination)
            || recipients.stream().anyMatch(b -> b.path("targetAccountId").asLong() == destination);
        run(amount, () -> api.request("POST", "transfers", body), response -> {
            ((Stage) amount.getScene().getWindow()).close();
            if (!known) dialog("SaveRecipient", c -> ((SaveRecipient) c).prepare(destination, nickname.getText()));
            workspace.refresh("Home");
        });
    }
}
