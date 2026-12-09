package com.fincarefrontend.transfers;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class Details {
    @FXML private Label date, amount, reference, name;
    public void show(JsonNode t) {
        date.setText(History.date(t));
        amount.setText(History.amount(t));
        reference.setText(t.path("referenceMessage").asText("—"));
        name.setText(History.counterparty(t));
    }
}
