package com.fincarefrontend.users;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

import static com.fincarefrontend.FinCareApp.*;

public class SettingsController {

    private final UserService userService = Factory.INSTANCE.getUserService();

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
        first.setText(session.user.firstName());
        last.setText(session.user.lastName());
        email.setText(session.user.email());
    }

    @FXML
    private void save() {
        message.setText("");
        UserService.UpdateRequest request;
        try {
            request = UserService.profile(first.getText(), last.getText(), email.getText().strip(),
                    password.getText(), repeat.getText());
        } catch (IllegalArgumentException error) {
            message.setText(Language.text(error.getMessage()));
            return;
        }

        long owner = session.user.id();

        run(email, () -> {
            var result = userService.update(request);
            if (result.id() == null || result.id() != owner || result.email() == null) {
                throw new IOException("Invalid profile response");
            }
            return result;
        }, result -> {
            session.user = result;
            password.clear();
            repeat.clear();
            initialize();
            message.setText(Language.text("Updated successfully."));
        });
    }

    @FXML
    private void changeLanguage() throws IOException {
        Language.toggle();
        Parent root = loader("Workspace").load();
        stage.getScene().setRoot(root);
        workspace.settings();
    }
}
