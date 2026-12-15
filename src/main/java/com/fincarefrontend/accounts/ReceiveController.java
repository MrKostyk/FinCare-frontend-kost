package com.fincarefrontend.accounts;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import com.fincarefrontend.transfers.TransferService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;

import static com.fincarefrontend.FinCareApp.*;

public class ReceiveController {

    private final TransferService transferService = Factory.INSTANCE.getTransferService();

    @FXML
    private TextField number;

    @FXML
    private TextField amount;

    @FXML
    private Label feedback;

    @FXML
    private void initialize() {
        number.setText(session.account.accountNumber());
    }

    @FXML
    private void deposit() {
        var account = session.account;

        if (account.status() != Account.Status.ACTIVE) {
            feedback.setText(Language.text("Account must be active."));
            return;
        }

        BigDecimal value;

        try {
            value = Money.parseAmount(amount.getText());
        } catch (IllegalArgumentException error) {
            feedback.setText(Language.text("Enter a positive amount with up to two decimals."));
            return;
        }

        long adminAccountId = account.currency() == null ? 0 : switch (account.currency()) {
            case EUR -> 1L;
            case USD -> 2L;
            case UAH -> 3L;
        };

        if (adminAccountId == 0) {
            feedback.setText(Language.text("This currency cannot be deposited."));
            return;
        }

        feedback.setText("");

        long accountId = account.id();
        var request = new TransferService.DepositRequest(accountId, value);

        run(amount, () -> transferService.deposit(request, adminAccountId), result -> {
            ((Stage) amount.getScene().getWindow()).close();
            workspace.refresh("Home");
        });
    }
}
