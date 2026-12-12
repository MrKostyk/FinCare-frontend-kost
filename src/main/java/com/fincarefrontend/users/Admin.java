package com.fincarefrontend.users;

import com.fincarefrontend.api.UsersFetcher;
import com.fincarefrontend.Language;
import com.fincarefrontend.api.AccountsFetcher;
import java.util.concurrent.Callable;
import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.Workspace;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import static com.fincarefrontend.FinCareApp.*;

public class Admin {
    @FXML
    private ListView<JsonNode> users;
    @FXML
    private ComboBox<AdminAccounts.Entry> account;
    @FXML
    private Label message;

    @FXML
    private void initialize() {
        account.setOnAction(event -> updateButtons());
        updateButtons();
        users.setCellFactory(view -> new ListCell<>() {
            @Override
            protected void updateItem(JsonNode u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty ? "" : u.path("firstName").asText() + " " + u.path("lastName").asText() + " · " + u.path("email").asText() + " · " + Language.text(u.path("status").asText()));
            }
        });
        users.getSelectionModel().selectedItemProperty().addListener((obs, previous, selected) -> {
            account.setValue(null);
            account.getItems().clear();
            if (selected == null) return;
            run(users, () -> AdminAccounts.forUser(selected.path("id").asLong()), entries -> {
                account.getItems().setAll(entries);
                updateButtons();
                if (entries.size() == 1) account.getSelectionModel().selectFirst();
                message.setText(entries.isEmpty() ? Language.text("No matching accounts") : "");
            });
        });
        users.sceneProperty().addListener((obs, previous, scene) -> {
            if (scene != null) Platform.runLater(this::reload);
        });
    }

    @FXML
    private Button activateBank, freezeBank;

    private void updateButtons() {
        var entry = account.getValue();
        activateBank.setDisable(entry == null || entry.status().equals("ACTIVE"));
        freezeBank.setDisable(entry == null || !entry.status().equals("ACTIVE"));
    }

    private void reload() {
        run(users, () -> UsersFetcher.all(), data -> users.getItems().setAll(Workspace.rows(data)));
    }

    @FXML
    private void activate() {
        updateUser("activate");
    }

    @FXML
    private void suspend() {
        updateUser("deactivate");
    }

    @FXML
    private void activateAccount() {
        updateAccount("activate");
    }

    @FXML
    private void freeze() {
        updateAccount("freeze");
    }

    private void updateUser(String action) {
        var selected = users.getSelectionModel().getSelectedItem();
        if (selected == null) {
            message.setText(Language.text("Select a user first."));
            return;
        }
        change(() -> UsersFetcher.change(selected.path("id").asLong(), action), selected.path("email").asText());
    }

    private void updateAccount(String action) {
        var selected = account.getValue();
        if (selected == null) {
            message.setText(Language.text("Select a bank account."));
            return;
        }
        change(() -> AccountsFetcher.change(selected.id(), action), selected.label());
    }

    private void change(Callable<JsonNode> operation, String subject) {
        var confirm = new Alert(Alert.AlertType.CONFIRMATION, Language.text("Confirm this change?") + "\n" + subject);
        confirm.initOwner(stage);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        run(users, operation, result -> {
            message.setText(Language.text("Updated successfully."));
            workspace.refresh("Admin");
        });
    }
}
