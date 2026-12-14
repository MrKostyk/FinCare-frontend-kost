package com.fincarefrontend.accounts;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

import static com.fincarefrontend.FinCareApp.account;

public class ReceiveController {
    @FXML
    private TextField number;

    @FXML
    private void initialize() {
        number.setText(account.path("accountNumber").asText());
    }
}