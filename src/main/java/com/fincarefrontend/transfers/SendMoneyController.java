package com.fincarefrontend.transfers;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.*;

import static com.fincarefrontend.FinCareApp.*;

public class SendMoneyController {

    private final TransferDao transferDao = Factory.INSTANCE.getTransferDao();

    private record Choice(long id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    @FXML
    private Label source;

    @FXML
    private Label message;

    @FXML
    private ComboBox<Choice> recipient;

    @FXML
    private TextField amount;

    @FXML
    private TextField reference;

    @FXML
    private VBox form;

    @FXML
    private SaveRecipientController formController;

    @FXML
    private Button sendButton;
    private Choice create;
    private final Map<Long, Choice> savedChoices = new HashMap<>();

    @FXML
    private void initialize() {
        source.setText(Language.text("From ") + account.path("accountNumber").asText()
                + " · " + account.path("currency").asText());
        create = new Choice(0, Language.text("New recipient"));
        recipient.getItems().add(create);
        for (var item : recipients) addSaved(item);
        for (var own : accounts) {
            if (own.path("id").asLong() != account.path("id").asLong() && "ACTIVE".equals(own.path("status").asText())) {
                recipient.getItems().add(new Choice(own.path("id").asLong(), fullName()
                        + " · " + own.path("currency").asText() + " · " + own.path("accountNumber").asText()));
            }
        }
        recipient.valueProperty().addListener((obs, previous, selected) -> updateForm());
        formController.afterSave(item -> {
            recipient.setValue(addSaved(item));
            message.setText(Language.text("Recipient saved."));
        });
        if (recipient.getItems().size() == 1) recipient.setValue(create);
        updateForm();
        recipient.sceneProperty().addListener((obs, old, scene) -> {
            if (scene != null && !recipients.isEmpty()) loadNumbers();
        });
    }

    private Choice addSaved(JsonNode item) {
        long id = item.path("targetAccountId").asLong();
        String number = workspace.numbers.number(id);
        var choice = new Choice(id, item.path("nickname").asText() + " · " + item.path("currency").asText()
                + (number.isEmpty() ? "" : " · " + number));
        Choice previous = savedChoices.put(id, choice);
        if (previous == null) {
            recipient.getItems().add(choice);
        } else if (!previous.equals(choice)) {
            boolean selected = previous.equals(recipient.getValue());
            recipient.getItems().set(recipient.getItems().indexOf(previous), choice);
            if (selected) recipient.setValue(choice);
        }
        return choice;
    }

    private void loadNumbers() {
        var book = workspace.numbers;
        var saved = recipients;
        Thread.startVirtualThread(() -> {
            book.load(saved);
            Platform.runLater(() -> {
                if (workspace != null && workspace.numbers == book && recipient.getScene() != null) {
                    saved.forEach(this::addSaved);
                }
            });
        });
    }

    private void updateForm() {
        boolean adding = recipient.getValue() == create;
        form.setManaged(adding);
        form.setVisible(adding);
        sendButton.setDisable(adding || recipient.getValue() == null);
        message.setText("");
        if (recipient.getScene() != null && recipient.getScene().getWindow() instanceof Stage window) {
            window.sizeToScene();
        }
    }

    static BigDecimal parseAmount(String input) {
        String normalized = input.strip().replace(',', '.');
        if (!normalized.matches("[0-9]+([.][0-9]{1,2})?")) throw new IllegalArgumentException();
        BigDecimal value = new BigDecimal(normalized);
        if (value.signum() <= 0) throw new IllegalArgumentException();
        return value;
    }

    @FXML
    private void send() {
        if (recipient.getValue() == null || recipient.getValue() == create) {
            message.setText(Language.text("Choose a saved recipient or another active account."));
            return;
        }
        long id = recipient.getValue().id();
        BigDecimal value;
        try {
            value = parseAmount(amount.getText());
            if (value.signum() <= 0 || id <= 0 || id == account.path("id").asLong())
                throw new IllegalArgumentException();
        } catch (IllegalArgumentException e) {
            message.setText(Language.text("Enter a positive amount with up to two decimals."));
            return;
        }
        var confirm = new Alert(Alert.AlertType.CONFIRMATION, value.toPlainString() + " "
                + account.path("currency").asText() + " → " + recipient.getValue().label());
        confirm.initOwner(amount.getScene().getWindow());
        confirm.setHeaderText(Language.text("Send money"));
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        var body = Map.of("senderAccountId", account.path("id").asLong(), "recipientAccountId", id, "sourceAmount", value, "referenceMessage", reference.getText());
        run(amount, () -> transferDao.send(body), response -> {
            ((Stage) amount.getScene().getWindow()).close();
            workspace.refresh("Home");
        });
    }
}