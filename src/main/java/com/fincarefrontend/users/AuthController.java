package com.fincarefrontend.users;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.time.LocalDate;

import static com.fincarefrontend.FinCareApp.*;

public class AuthController {

    private final AuthService authService = Factory.INSTANCE.getAuthService();

    @FXML
    private TextField email;

    @FXML
    private TextField first;

    @FXML
    private TextField last;

    @FXML
    private PasswordField password;

    @FXML
    private Label message;

    @FXML
    private DatePicker birth;

    @FXML
    private void initialize() {
        password.setOnAction(e -> {
            if (birth == null) login();
            else register();
        });
        if (birth != null) birth.setEditable(false);
    }

    @FXML
    private void registration() {
        screen("Register", 440, 530);
    }

    @FXML
    private void back() {
        screen("Login", 440, 455);
    }

    @FXML
    private void login() {
        signIn();
    }

    @FXML
    private void language() {
        Language.toggle();
        back();
    }

    private void signIn() {
        run(email, () -> authService.login(email.getText().strip(), password.getText()), response -> {
            session.user = response.user();
            api.token = response.token();
            screen("Workspace", 1140, 710);
            workspace.refresh(adminRole() ? "Admin" : "Home");
        });
    }

    @FXML
    private void register() {
        if (!AuthService.adult(birth.getValue(), LocalDate.now())) {
            message.setText(Language.text("Select your date of birth. You must be at least 18."));
            return;
        }

        if (!AuthService.validPassword(password.getText())) {
            message.setText(Language.text("Use at least eight characters."));
            return;
        }

        var request = new AuthService.RegisterRequest(email.getText().strip(), password.getText(),
                first.getText().strip(), last.getText().strip());

        run(email, () -> authService.register(request), response -> {
            AuthController login = screen("Login", 440, 470);
            login.email.setText(request.email());
            login.message.setText(Language.text("Awaiting admin approval."));
        });
    }
}
