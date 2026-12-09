package com.fincarefrontend.users;

import com.fincarefrontend.FinCareApp;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;
import java.util.Map;
import static com.fincarefrontend.FinCareApp.*;

public class Auth {
    @FXML private TextField email, first, last;
    @FXML private PasswordField password;
    @FXML private Label message;
    @FXML private DatePicker birth;

    @FXML private void initialize() {
        password.setOnAction(e -> { if (birth == null) login(); else register(); });
        if (birth != null) birth.setEditable(false);
    }

    public static boolean adult(LocalDate birthday, LocalDate today) {
        return birthday != null && !birthday.plusYears(18).isAfter(today);
    }

    @FXML private void registration() { screen("Register", 440, 530); }
    @FXML private void back() { screen("Login", 440, 455); }
    @FXML private void login() { signIn(false); }
    @FXML private void admin() { signIn(true); }

    private void signIn(boolean adminEntry) {
        var body = Map.of("email", email.getText().strip(), "password", password.getText());
        run(email, () -> api.request("POST", "auth/login", body), response -> {
            if (adminEntry && !response.path("user").path("role").asText().equals("ADMIN")) {
                message.setText("Administrator access is required.");
                return;
            }
            user = response.get("user");
            api.token = response.path("token").asText();
            screen("Workspace", 1140, 710);
            workspace.refresh(adminEntry ? "Admin" : "Home");
        });
    }

    @FXML private void register() {
        if (!adult(birth.getValue(), LocalDate.now())) {
            message.setText("Select your date of birth. You must be at least 18.");
            return;
        }
        var body = Map.of("email", email.getText().strip(), "password", password.getText(),
            "firstName", first.getText().strip(), "lastName", last.getText().strip());
        run(email, () -> api.request("POST", "auth/register", body), response -> {
            back();
            ((Label) FinCareApp.stage.getScene().lookup("#message")).setText("Registered. You can sign in after administrator approval.");
        });
    }
}
