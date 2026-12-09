package com.fincarefrontend.users;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.Workspace;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import static com.fincarefrontend.FinCareApp.*;

public class Admin {
    @FXML private ListView<JsonNode> users;
    @FXML private TextField account;
    @FXML private Label message;
    @FXML private void initialize() {
        users.setCellFactory(view -> new ListCell<>() {
            @Override protected void updateItem(JsonNode u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty ? "" : u.path("firstName").asText() + " " + u.path("lastName").asText() + " · " + u.path("email").asText() + " · " + u.path("status").asText());
            }
        });
        users.sceneProperty().addListener((obs, previous, scene) -> {
            if (scene != null) Platform.runLater(this::reload);
        });
    }
    private void reload() { run(users, () -> api.get("users"), data -> users.getItems().setAll(Workspace.rows(data))); }
    @FXML private void activate() { updateUser("activate"); }
    @FXML private void suspend() { updateUser("deactivate"); }
    @FXML private void activateAccount() { updateAccount("activate"); }
    @FXML private void freeze() { updateAccount("freeze"); }
    private void updateUser(String action) {
        var selected = users.getSelectionModel().getSelectedItem();
        if (selected == null) { message.setText("Select a user first."); return; }
        change("users/" + selected.path("id").asLong() + "/" + action);
    }
    private void updateAccount(String action) {
        if (!account.getText().strip().matches("[1-9][0-9]*")) { message.setText("Enter an account ID."); return; }
        change("accounts/" + account.getText().strip() + "/" + action);
    }
    private void change(String path) {
        var confirm = new Alert(Alert.AlertType.CONFIRMATION, "Confirm action: " + path);
        confirm.initOwner(stage);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        run(users, () -> api.request("PATCH", path, null), result -> {
            message.setText("Updated successfully.");
            reload();
        });
    }
}
