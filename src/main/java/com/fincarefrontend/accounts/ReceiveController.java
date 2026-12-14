package com.fincarefrontend.accounts;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import com.fincarefrontend.transfers.TransferDao;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;

import static com.fincarefrontend.FinCareApp.*;

public class ReceiveController {

    private final TransferDao transferDao = Factory.INSTANCE.getTransferDao();

    @FXML
    private TextField number;

    @FXML
    private TextField amount;

    @FXML
    private Label feedback;

    @FXML
    private void initialize() {
        number.setText(account.path("accountNumber").asText());
    }

    @FXML
    private void deposit() {
        if (!"ACTIVE".equals(account.path("status").asText())) {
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

        long adminAccountId = switch (account.path("currency").asText()) {
            case "EUR" -> 1L;
            case "USD" -> 2L;
            case "UAH" -> 3L;
            default -> 0L;
        };

        if (adminAccountId == 0) {
            feedback.setText(Language.text("This currency cannot be deposited."));
            return;
        }

        feedback.setText("");
        long accountId = account.path("id").asLong();

        run(amount, () -> transferDao.deposit(accountId, value, adminAccountId), result -> {
            ((Stage) amount.getScene().getWindow()).close();
            workspace.refresh("Home");
        });
    }
}
