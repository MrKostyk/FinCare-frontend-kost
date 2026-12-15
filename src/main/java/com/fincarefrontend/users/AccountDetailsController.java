package com.fincarefrontend.users;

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
    private Label numberLabel;

    @FXML
    private Label number;

    @FXML
    private Label currencyLabel;

    @FXML
    private Label currency;

    @FXML
    private Label balanceLabel;

    @FXML
    private Label balance;

    @FXML
    private Label status;

    @FXML
    private Label openedLabel;

    @FXML
    private Label opened;

    public void show(User client, AdminAccountService.Entry entry) {
        if (!FinCareApp.adminRole())
            throw new IllegalStateException("Admin access required");

        owner.setText(client.fullName());
        email.setText(client.email());
        accountId.setText(Long.toString(entry.id()));
        showRow(numberLabel, number, entry.number());
        showRow(currencyLabel, currency, entry.currency());
        showRow(balanceLabel, balance, entry.balance());
        status.setText(entry.status() == null ? "" : Language.text(entry.status().name()));
        showRow(openedLabel, opened, entry.opened() == null ? "" : entry.opened().replace('T', ' '));
    }

    private void showRow(Label label, Label value, String text) {
        boolean visible = !blank(text);

        label.setVisible(visible);
        label.setManaged(visible);
        value.setVisible(visible);
        value.setManaged(visible);
        value.setText(visible ? text : "");
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    @FXML
    private void close() {
        ((Stage) accountId.getScene().getWindow()).close();
    }
}
