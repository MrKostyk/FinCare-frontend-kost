package com.fincarefrontend.accounts;

import com.fincarefrontend.Factory;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Map;

import static com.fincarefrontend.FinCareApp.*;

public class NewAccountController {

    private final AccountDao accountDao = Factory.INSTANCE.getAccountDao();

    private enum Currency {EUR, USD, UAH}

    @FXML
    private ComboBox<Currency> currency;

    @FXML
    private void initialize() {
        currency.getItems().setAll(Currency.values());
        currency.getSelectionModel().selectFirst();
    }

    @FXML
    private void open() {
        var body = Map.of("currency", currency.getValue().name());
        run(currency, () -> accountDao.open(body), created -> {
            account = created;
            ((Stage) currency.getScene().getWindow()).close();
            workspace.refresh("Home");
        });
    }
}
