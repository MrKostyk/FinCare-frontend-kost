package com.fincarefrontend.accounts;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import static com.fincarefrontend.FinCareApp.account;

public class Receive {
    @FXML private TextField number, id;
    @FXML private void initialize() {
        number.setText(account.path("accountNumber").asText());
        id.setText(account.path("id").asText());
    }
}
