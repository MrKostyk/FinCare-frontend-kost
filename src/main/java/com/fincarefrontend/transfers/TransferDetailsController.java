package com.fincarefrontend.transfers;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import static com.fincarefrontend.FinCareApp.*;

public class TransferDetailsController {
    @FXML
    private Label date;

    @FXML
    private Label amount;

    @FXML
    private Label reference;

    @FXML
    private Label name;

    @FXML
    private Button saveContact;
    private long otherAccount;

    @FXML
    private void save() {
        ((Stage) name.getScene().getWindow()).close();
        dialog("SaveRecipient", controller -> ((SaveRecipientController) controller).prepare(otherAccount));
    }

    public void show(JsonNode t) {
        long sender = t.path("senderAccountId").asLong();
        otherAccount = sender == account.path("id").asLong() ? t.path("recipientAccountId").asLong() : sender;
        boolean canSave = otherAccount > 0 && t.path("type").asText().equals("TRANSFER")
                && accounts.stream().noneMatch(a -> a.path("id").asLong() == otherAccount)
                && recipients.stream().noneMatch(b -> b.path("targetAccountId").asLong() == otherAccount);
        saveContact.setVisible(canSave);
        saveContact.setManaged(canSave);
        date.setText(TransferService.date(t));
        amount.setText(TransferService.amount(t));
        reference.setText(t.path("referenceMessage").asText("—"));
        name.setText(TransferService.counterparty(t));
    }
}
