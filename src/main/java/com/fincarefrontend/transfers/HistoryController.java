package com.fincarefrontend.transfers;

import com.fincarefrontend.Language;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

import static com.fincarefrontend.FinCareApp.*;

public class HistoryController {

    @FXML
    private TableView<Transfer> table;

    @FXML
    private TableColumn<Transfer, String> date;

    @FXML
    private TableColumn<Transfer, String> amount;

    @FXML
    private TableColumn<Transfer, String> name;

    @FXML
    private Label caption;

    @FXML
    private void initialize() {
        caption.setText(session.account == null
                ? Language.text("Open an account to see transactions.") : session.account.accountNumber());
        date.setCellValueFactory(c -> new ReadOnlyStringWrapper(TransferService.date(c.getValue())));
        amount.setCellValueFactory(c -> new ReadOnlyStringWrapper(TransferService.amount(c.getValue(), session)));
        name.setCellValueFactory(c -> new ReadOnlyStringWrapper(TransferService.counterparty(c.getValue(), session)));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getItems().setAll(TransferService.sorted(session.transfers));
        table.setPlaceholder(new Label(Language.text("No transactions yet")));
        table.setRowFactory(view -> {
            var row = new TableRow<Transfer>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 1) open(row.getItem());
            });
            return row;
        });
    }

    @FXML
    private void details() {
        var selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) open(selected);
    }

    public static void open(Transfer transfer) {
        dialog("TransferDetails", controller -> ((TransferDetailsController) controller).show(transfer));
    }
}
