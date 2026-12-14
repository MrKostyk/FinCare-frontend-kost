package com.fincarefrontend.users;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.Map;

import static com.fincarefrontend.FinCareApp.*;

public class AuthController {

    private final AuthDao authDao = Factory.INSTANCE.getAuthDao();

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
        run(email, () -> authDao.login(body), response -> {
            user = response.get("user");
            api.token = response.path("token").asText();
            screen("Workspace", 1140, 710);
            workspace.refresh(adminRole() ? "Admin" : "Home");
        });
    }

    static boolean validPassword(String value) {
        return value != null && !value.isBlank() && value.length() >= 8;
    }

    @FXML
    private void register() {
        if (!adult(birth.getValue(), LocalDate.now())) {
            message.setText(Language.text("Select your date of birth. You must be at least 18."));
            return;
        }
        if (!validPassword(password.getText())) {
            message.setText(Language.text("Use at least eight characters."));
            return;
        }
        var body = Map.of("email", email.getText().strip(), "password", password.getText(),
                "firstName", first.getText().strip(), "lastName", last.getText().strip());
        run(email, () -> authDao.register(body), response -> {
            AuthController login = screen("Login", 440, 470);
            login.email.setText(body.get("email"));
            login.message.setText(Language.text("Awaiting admin approval."));
        });
    }
}
