package com.fincarefrontend.transfers;

import com.fincarefrontend.Language;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;


import static com.fincarefrontend.FinCareApp.*;

public class HistoryController {
    @FXML
    private TableView<JsonNode> table;

    @FXML
    private TableColumn<JsonNode, String> date;

    @FXML
    private TableColumn<JsonNode, String> amount;

    @FXML
    private TableColumn<JsonNode, String> name;

    @FXML
    private Label caption;

    @FXML
    private void initialize() {
        caption.setText(account == null ? Language.text("Open an account to see transactions.") : account.path("accountNumber").asText());
        date.setCellValueFactory(c -> new ReadOnlyStringWrapper(TransferService.date(c.getValue())));
        amount.setCellValueFactory(c -> new ReadOnlyStringWrapper(TransferService.amount(c.getValue())));
        name.setCellValueFactory(c -> new ReadOnlyStringWrapper(TransferService.counterparty(c.getValue())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getItems().setAll(TransferService.sorted());
        table.setPlaceholder(new Label(Language.text("No transactions yet")));
        table.setRowFactory(v -> {
            var row = new TableRow<JsonNode>();
            row.setOnMouseClicked(e -> {
                if (!row.isEmpty() && e.getClickCount() == 1) open(row.getItem());
            });
            return row;
        });
    }

    @FXML
    private void details() {
        var selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) open(selected);
    }

    public static void open(JsonNode t) {
        dialog("TransferDetails", c -> ((TransferDetailsController) c).show(t));
    }
}
