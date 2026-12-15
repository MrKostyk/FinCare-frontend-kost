package com.fincarefrontend.users;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import com.fincarefrontend.accounts.Account;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;

import java.util.Objects;

import static com.fincarefrontend.FinCareApp.*;

public class AdminController {

    private final UserService userService = Factory.INSTANCE.getUserService();
    private final AdminAccountService accountService = Factory.INSTANCE.getAdminAccountService();

    @FXML
    private ListView<User> users;

    @FXML
    private ListView<AdminAccountService.Entry> bankAccounts;

    @FXML
    private Label message;

    @FXML
    private Button activateBank;

    @FXML
    private Button freezeBank;

    @FXML
    private Button activateUser;

    @FXML
    private Button suspendUser;

    @FXML
    private void initialize() {
        users.setCellFactory(view -> new ListCell<>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null
                        : item.fullName() + " · " + item.email() + " · "
                        + Language.text(item.status() == null ? "" : item.status().name()));
            }
        });
        bankAccounts.setCellFactory(view -> accountCell());
        bankAccounts.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                showAccount(bankAccounts.getSelectionModel().getSelectedItem());
            }
        });
        bankAccounts.getSelectionModel().selectedItemProperty().addListener((obs, old, entry) -> updateButtons());
        users.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> loadAccounts(selected));
        updateButtons();
        users.sceneProperty().addListener((obs, previous, scene) -> {
            if (scene != null) Platform.runLater(() -> {
                if (users.getScene() == scene && scene.getWindow() != null) {
                    run(users, userService::all, data -> users.getItems().setAll(data));
                }
            });
        });
    }

    private void loadAccounts(User selected) {
        bankAccounts.getItems().clear();
        message.setText("");
        bankAccounts.setPlaceholder(new Label(Language.text(selected == null
                ? "Select a user first." : "No matching accounts")));
        updateButtons();

        if (selected == null)
            return;

        long owner = selected.id();
        boolean own = Objects.equals(selected.id(), session.user.id());

        run(users, () -> accountService.forUser(owner, own), entries -> {
            var current = users.getSelectionModel().getSelectedItem();

            if (current == null || !Objects.equals(current.id(), selected.id()))
                return;

            bankAccounts.getItems().setAll(entries);

            if (entries.size() == 1)
                bankAccounts.getSelectionModel().selectFirst();

            updateButtons();
        });
    }

    private ListCell<AdminAccountService.Entry> accountCell() {
        var cell = new ListCell<AdminAccountService.Entry>() {
            @Override
            protected void updateItem(AdminAccountService.Entry entry, boolean empty) {
                super.updateItem(entry, empty);
                setText(empty || entry == null ? null : entry.toString());
            }
        };

        cell.setOnMouseClicked(event -> {
            if (!cell.isEmpty() && event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                showAccount(cell.getItem());
            }
        });

        return cell;
    }

    private void showAccount(AdminAccountService.Entry entry) {
        var owner = users.getSelectionModel().getSelectedItem();

        if (!adminRole() || entry == null || owner == null)
            return;

        dialog("AccountDetails", controller -> ((AccountDetailsController) controller).show(owner, entry));
    }

    private void updateButtons() {
        var selected = users.getSelectionModel().getSelectedItem();
        boolean active = selected != null && selected.active();

        activateUser.setDisable(selected == null || active);
        suspendUser.setDisable(!active);

        var entry = bankAccounts.getSelectionModel().getSelectedItem();

        activateBank.setDisable(entry == null || !entry.canActivate());
        activateBank.setText(Language.text(entry != null && entry.status() == Account.Status.FROZEN
                ? "Unfreeze account" : "Activate account"));
        freezeBank.setDisable(entry == null || entry.status() != Account.Status.ACTIVE);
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

        if (selected == null || !confirm(selected.email()))
            return;

        int index = users.getSelectionModel().getSelectedIndex();
        long id = selected.id();

        run(users, () -> switch (action) {
            case "activate" -> userService.activate(id);
            default -> userService.deactivate(id);
        }, result -> {
            users.getItems().set(index, result);
            users.getSelectionModel().select(index);
            updateButtons();
            message.setText(Language.text("Updated successfully."));
        });
    }

    private void updateAccount(String action) {
        var client = users.getSelectionModel().getSelectedItem();
        var selected = bankAccounts.getSelectionModel().getSelectedItem();

        if (client == null || selected == null)
            return;

        String verb = action.equals("activate") ? activateBank.getText() : freezeBank.getText();

        if (!confirm(verb + "\n" + client.email() + "\n" + selected))
            return;

        long owner = client.id();
        int index = bankAccounts.getSelectionModel().getSelectedIndex();

        message.setText("");
        run(users, () -> accountService.change(owner, selected, action), updated -> {
            bankAccounts.getItems().set(index, updated);
            bankAccounts.getSelectionModel().clearAndSelect(index);
            updateButtons();
            message.setText(Language.text("Updated successfully.") + " "
                    + Language.text(updated.status().name()));
            if (Objects.equals(owner, session.user.id()))
                workspace.refresh("Admin");
        });
    }

    private boolean confirm(String subject) {
        var dialog = new Alert(Alert.AlertType.CONFIRMATION, subject);

        dialog.setHeaderText(Language.text("Confirm this change?"));
        dialog.initOwner(stage);

        return dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
