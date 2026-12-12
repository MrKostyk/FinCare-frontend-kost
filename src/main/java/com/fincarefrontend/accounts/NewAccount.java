package com.fincarefrontend.accounts;

import com.fincarefrontend.api.AccountsFetcher;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Map;

import static com.fincarefrontend.FinCareApp.*;

public class NewAccount {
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
        run(currency, () -> AccountsFetcher.open(body), created -> {
            account = created;
            ((Stage) currency.getScene().getWindow()).close();
            workspace.refresh("Home");
        });
    }
}
