package com.fincarefrontend.users;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static com.fincarefrontend.FinCareApp.*;

public class SettingsController {

    private final UserDao userDao = Factory.INSTANCE.getUserDao();

    @FXML
    private TextField first;

    @FXML
    private TextField last;

    @FXML
    private TextField email;

    @FXML
    private PasswordField password;

    @FXML
    private PasswordField repeat;

    @FXML
    private Label message;

    @FXML
    private void initialize() {
        first.setText(user.path("firstName").asText());
        last.setText(user.path("lastName").asText());
        email.setText(user.path("email").asText());
    }

    static Map<String, String> profile(String first, String last, String email, String password, String repeat) {
        if (first.isBlank() || last.isBlank() || first.length() > 100 || last.length() > 100
                || email.length() > 255 || !email.matches("[^@\\s]+@[^@\\s]+")) {
            throw new IllegalArgumentException("Check your name and email.");
        }
        var body = new HashMap<>(Map.of("firstName", first.strip(), "lastName", last.strip(), "email", email));
        if (!password.equals(repeat)) throw new IllegalArgumentException("Passwords do not match.");
        if (!password.isEmpty()) {
            if (password.isBlank() || password.length() < 8) {
                throw new IllegalArgumentException("Use at least eight characters.");
            }
            body.put("password", password);
        }
        return body;
    }

    @FXML
    private void save() {
        message.setText("");
        Map<String, String> changes;
        try {
            changes = profile(first.getText(), last.getText(), email.getText().strip(),
                    password.getText(), repeat.getText());
        } catch (IllegalArgumentException error) {
            message.setText(Language.text(error.getMessage()));
            return;
        }
        long owner = user.path("id").asLong();
        run(email, () -> {
            var result = userDao.update(changes);
            if (result.path("id").asLong() != owner || !result.hasNonNull("email")) {
                throw new IOException("Invalid profile response");
            }
            return result;
        }, result -> {
            user = result;
            password.clear();
            repeat.clear();
            initialize();
            message.setText(Language.text("Updated successfully."));
        });
    }

    @FXML
    private void changeLanguage() throws IOException {
        var numbers = workspace.numbers;
        Language.toggle();
        Parent root = loader("Workspace").load();
        workspace.numbers = numbers;
        stage.getScene().setRoot(root);
        workspace.settings();
    }
}
