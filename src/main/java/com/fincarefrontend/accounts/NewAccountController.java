package com.fincarefrontend.accounts;

import com.fincarefrontend.Factory;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;

import static com.fincarefrontend.FinCareApp.*;

public class NewAccountController {

    private final AccountService accountService = Factory.INSTANCE.getAccountService();

    @FXML
    private ComboBox<Account.Currency> currency;

    @FXML
    private void initialize() {
        currency.getItems().setAll(Account.Currency.values());
        currency.getSelectionModel().selectFirst();
    }

    @FXML
    private void open() {
        var selected = currency.getValue();

        run(currency, () -> accountService.open(selected), created -> {
            session.account = created;
            ((Stage) currency.getScene().getWindow()).close();
            workspace.refresh("Home");
        });
    }
}
