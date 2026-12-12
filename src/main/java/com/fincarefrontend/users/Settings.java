package com.fincarefrontend.users;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

import static com.fincarefrontend.FinCareApp.*;

public class Settings {
    @FXML
    private TextField name, email;

    @FXML
    private void initialize() {
        name.setText(fullName());
        email.setText(user.path("email").asText());
    }
}
