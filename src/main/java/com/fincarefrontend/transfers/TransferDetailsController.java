package com.fincarefrontend.transfers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.util.Objects;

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

    public void show(Transfer transfer) {
        Long sender = transfer.senderAccountId();
        Long other = Objects.equals(sender, session.account.id()) ? transfer.recipientAccountId() : sender;

        otherAccount = other == null ? 0 : other;

        boolean canSave = otherAccount > 0 && transfer.type() == Transfer.Type.TRANSFER
                && session.accounts.stream().noneMatch(account -> Objects.equals(account.id(), otherAccount))
                && session.recipients.stream().noneMatch(item -> Objects.equals(item.targetAccountId(), otherAccount));

        saveContact.setVisible(canSave);
        saveContact.setManaged(canSave);
        date.setText(TransferService.date(transfer));
        amount.setText(TransferService.amount(transfer, session));
        reference.setText(transfer.referenceMessage() == null || transfer.referenceMessage().isBlank()
                ? "—" : transfer.referenceMessage());
        name.setText(TransferService.counterparty(transfer, session));
    }
}
