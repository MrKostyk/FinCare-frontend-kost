package com.fincarefrontend.users;

import com.fincarefrontend.api.AuthFetcher;
import com.fincarefrontend.FinCareApp;
import com.fincarefrontend.Language;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.Map;

import static com.fincarefrontend.FinCareApp.*;

public class Auth {
    @FXML
    private TextField email, first, last;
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

    public static boolean adult(LocalDate birthday, LocalDate today) {
        return birthday != null && !birthday.plusYears(18).isAfter(today);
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
        var body = Map.of("email", email.getText().strip(), "password", password.getText());
        run(email, () -> AuthFetcher.login(body), response -> {
            user = response.get("user");
            api.token = response.path("token").asText();
            screen("Workspace", 1140, 710);
            workspace.refresh(adminRole() ? "Admin" : "Home");
        });
    }

    @FXML
    private void register() {
        if (!adult(birth.getValue(), LocalDate.now())) {
            message.setText(Language.text("Select your date of birth. You must be at least 18."));
            return;
        }
        var body = Map.of("email", email.getText().strip(), "password", password.getText(),
                "firstName", first.getText().strip(), "lastName", last.getText().strip());
        run(email, () -> AuthFetcher.register(body), response -> {
            back();
            ((Label) FinCareApp.stage.getScene().lookup("#message")).setText(Language.text("Registered. You can sign in after administrator approval."));
        });
    }
}
