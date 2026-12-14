package com.fincarefrontend.users;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.FinCareApp;
import com.fincarefrontend.Language;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AccountDetailsController {

    @FXML
    private Label owner;

    @FXML
    private Label email;

    @FXML
    private Label accountId;

    @FXML
    private Label number;

    @FXML
    private Label currency;

    @FXML
    private Label balance;

    @FXML
    private Label status;

    @FXML
    private Label opened;

    @FXML
    private Label notice;

    public void show(JsonNode client, AdminAccountService.Entry entry) {
        if (!FinCareApp.adminRole()) throw new IllegalStateException("Admin access required");
        owner.setText(client.path("firstName").asText() + " " + client.path("lastName").asText());
        email.setText(client.path("email").asText());
        accountId.setText(Long.toString(entry.id()));
        number.setText(display(entry.number()));
        currency.setText(display(entry.currency()));
        balance.setText(display(entry.balance()));
        status.setText(Language.text(entry.status()));
        opened.setText(display(entry.opened().replace('T', ' ')));
        boolean incomplete = entry.number().isBlank() || entry.balance().isBlank() || entry.opened().isBlank();
        notice.setVisible(incomplete);
        notice.setManaged(incomplete);
    }

    private String display(String value) {
        return value.isBlank() ? Language.bundle().getString("account.unavailable") : value;
    }

    @FXML
    private void close() {
        ((Stage) accountId.getScene().getWindow()).close();
    }
}
