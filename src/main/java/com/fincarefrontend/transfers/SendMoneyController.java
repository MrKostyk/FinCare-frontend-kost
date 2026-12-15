package com.fincarefrontend.transfers;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import com.fincarefrontend.accounts.Account;
import com.fincarefrontend.accounts.Money;
import com.fincarefrontend.beneficiaries.Beneficiary;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.fincarefrontend.FinCareApp.*;

public class SendMoneyController {

    private final TransferService transferService = Factory.INSTANCE.getTransferService();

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
        source.setText(Language.text("From ") + session.account.accountNumber()
                + " · " + session.account.currency().name());
        create = new Choice(0, Language.text("New recipient"));
        recipient.getItems().add(create);

        for (var item : session.recipients)
            addSaved(item);

        for (Account own : session.accounts) {
            if (!Objects.equals(own.id(), session.account.id()) && own.status() == Account.Status.ACTIVE) {
                recipient.getItems().add(new Choice(own.id(), fullName()
                        + " · " + own.currency().name() + " · " + own.accountNumber()));
            }
        }

        recipient.valueProperty().addListener((obs, previous, selected) -> updateForm());
        formController.afterSave(item -> {
            recipient.setValue(addSaved(item));
            message.setText(Language.text("Recipient saved."));
        });

        if (recipient.getItems().size() == 1)
            recipient.setValue(create);

        updateForm();
    }

    private Choice addSaved(Beneficiary item) {
        long id = item.targetAccountId();
        String number = session.numbers.number(id);
        String currency = item.currency() == null ? "" : item.currency();

        var choice = new Choice(id, item.nickname() + " · " + currency
                + (number.isEmpty() ? "" : " · " + number));
        Choice previous = savedChoices.put(id, choice);

        if (previous == null) {
            recipient.getItems().add(choice);
        } else if (!previous.equals(choice)) {
            boolean selected = previous.equals(recipient.getValue());

            recipient.getItems().set(recipient.getItems().indexOf(previous), choice);

            if (selected)
                recipient.setValue(choice);
        }
        return choice;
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

    @FXML
    private void send() {
        if (recipient.getValue() == null || recipient.getValue() == create) {
            message.setText(Language.text("Choose a saved recipient or another active account."));
            return;
        }

        long id = recipient.getValue().id();
        BigDecimal value;

        try {
            value = Money.parseAmount(amount.getText());
            if (value.signum() <= 0 || id <= 0 || id == session.account.id()) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException error) {
            message.setText(Language.text("Enter a positive amount with up to two decimals."));
            return;
        }

        var confirm = new Alert(Alert.AlertType.CONFIRMATION, value.toPlainString() + " "
                + session.account.currency().name() + " → " + recipient.getValue().label());

        confirm.initOwner(amount.getScene().getWindow());
        confirm.setHeaderText(Language.text("Send money"));

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK)
            return;

        var request = new TransferService.TransferRequest(session.account.id(), id, value, reference.getText());

        run(amount, () -> transferService.send(request), response -> {
            ((Stage) amount.getScene().getWindow()).close();
            workspace.refresh("Home");
        });
    }
}
