package com.fincarefrontend.accounts;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import com.fincarefrontend.transfers.HistoryController;
import com.fincarefrontend.transfers.Transfer;
import com.fincarefrontend.transfers.TransferService;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import static com.fincarefrontend.FinCareApp.*;

public class HomeController {

    private final AccountService accountService = Factory.INSTANCE.getAccountService();

    @FXML
    private TilePane mainPage;

    @FXML
    private VBox accountCards;

    @FXML
    private VBox recentRows;

    @FXML
    private VBox legend;

    @FXML
    private Label avatar;

    @FXML
    private Label railName;

    @FXML
    private Label number;

    @FXML
    private Label balance;

    @FXML
    private Label accountStatus;

    @FXML
    private Label chartTotal;

    @FXML
    private Button sendButton;

    @FXML
    private Button receiveButton;

    @FXML
    private Button freezeButton;

    @FXML
    private Button deleteButton;

    @FXML
    private ComboBox<String> period;

    @FXML
    private PieChart chart;

    @FXML
    private void initialize() {
        mainPage.widthProperty().addListener((obs, previous, width) -> {
            double available = width.doubleValue() - mainPage.getInsets().getLeft() - mainPage.getInsets().getRight();
            int columns = available >= 1030 ? 3 : available >= 680 ? 2 : 1;
            mainPage.setPrefTileWidth(Math.max(1, Math.floor((available - 12 * (columns - 1)) / columns)));
        });
        mainPage.heightProperty().addListener((obs, previous, height) -> resizeTiles());
        mainPage.widthProperty().addListener((obs, previous, width) -> resizeTiles());

        String name = fullName().strip();

        railName.setText(name);
        avatar.setText(name.isEmpty() ? "?" : name.substring(0, 1));

        for (var item : session.accounts) {
            var button = new Button(item.label());

            button.setMaxWidth(Double.MAX_VALUE);

            boolean selected = session.account != null && Objects.equals(item.id(), session.account.id());

            button.getStyleClass().add(selected ? "primary" : "account-card");
            button.setOnAction(e -> workspace.select(item));
            accountCards.getChildren().add(button);
        }

        boolean active = session.account != null && session.account.status() == Account.Status.ACTIVE;

        number.setText(session.account == null
                ? Language.text("Open your first account") : session.account.accountNumber());
        balance.setText(session.account == null ? "" : Money.compact(session.account.balance()) + " "
                + session.account.currency().name());

        if (session.account != null) {
            balance.setTooltip(new Tooltip(session.account.balance().toPlainString() + " "
                    + session.account.currency().name()));
        }

        accountStatus.setText(session.account == null ? "" : Language.text(session.account.status().name()));
        sendButton.setDisable(!active);
        receiveButton.setDisable(session.account == null);

        boolean frozen = session.account != null && session.account.status() == Account.Status.FROZEN;

        freezeButton.setText(Language.text(frozen ? "Unfreeze account" : "Freeze account"));
        freezeButton.setDisable(!(active || frozen) || !adminRole());
        freezeButton.setVisible(adminRole());
        freezeButton.setManaged(adminRole());
        deleteButton.setDisable(session.account == null || session.account.status() == Account.Status.CLOSED);
        period.getItems().setAll(Language.text("Last 7 days"), Language.text("Last 30 days"),
                Language.text("Last 90 days"), Language.text("All time"));
        period.getSelectionModel().select(1);

        updateDashboard();

        TransferService.sorted(session.transfers).stream().limit(5).forEach(t -> {
            var row = new Hyperlink(TransferService.date(t) + "   "
                    + TransferService.counterparty(t, session) + "   " + TransferService.amount(t, session));
            row.setWrapText(true);
            row.setOnAction(e -> HistoryController.open(t));
            recentRows.getChildren().add(row);

        });
        if (session.transfers.isEmpty())
            recentRows.getChildren().add(new Label(Language.text("No transactions yet")));
    }

    @FXML
    private void updateDashboard() {
        if (period.getValue() == null)
            return;

        int days = switch (period.getSelectionModel().getSelectedIndex()) {
            case 0 -> 7;
            case 1 -> 30;
            case 2 -> 90;
            default -> 0;
        };

        var cutoff = LocalDate.now().minusDays(Math.max(0, days - 1)).atStartOfDay(ZoneId.systemDefault()).toInstant();

        Map<String, BigDecimal> sums = new LinkedHashMap<>();

        for (Transfer transfer : session.transfers) {
            Instant created = transfer.createdAt();

            if (session.account == null || transfer.sourceAmount() == null
                    || !Objects.equals(transfer.senderAccountId(), session.account.id())
                    || !transfer.completed()
                    || (days > 0 && (created == null || created.isBefore(cutoff)))) continue;

            sums.merge(TransferService.counterparty(transfer, session), transfer.sourceAmount(), BigDecimal::add);
        }

        chart.getData().clear();
        legend.getChildren().clear();

        sums.forEach((name, value) -> {
            chart.getData().add(new PieChart.Data(name, value.doubleValue()));
            legend.getChildren().add(new Label(name + "   " + Money.compact(value)));
        });
        chartTotal.setText(Money.compact(sums.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add)));
    }

    @FXML
    private void newAccount() {
        dialog("NewAccount", controller -> {
        });
    }

    @FXML
    private void sendFromMain() {
        dialog("SendMoney", controller -> {
        });
    }

    @FXML
    private void showProfile() {
        workspace.settings();
    }

    @FXML
    private void showHistory() {
        workspace.page("History");
    }

    @FXML
    private void receive() {
        dialog("Receive", controller -> {
        });
    }

    @FXML
    private void freezeMain() {
        confirm(session.account.status() == Account.Status.FROZEN ? "activate" : "freeze");
    }

    @FXML
    private void closeMain() {
        confirm("close");
    }

    private void confirm(String action) {
        var alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION,
                Language.text(switch (action) {
                    case "activate" -> "Unfreeze account";
                    case "freeze" -> "Freeze this account?";
                    default -> "Close this account?";
                }) + "\n" + number.getText());

        alert.initOwner(stage);

        if (alert.showAndWait().orElse(javafx.scene.control.ButtonType.CANCEL)
                != javafx.scene.control.ButtonType.OK) return;

        long key = session.account.id();

        run(number, () -> switch (action) {
            case "activate" -> accountService.activate(key);
            case "freeze" -> accountService.freeze(key);
            default -> accountService.close(key);
        }, result -> workspace.refresh("Home"));
    }

    private void resizeTiles() {
        var insets = mainPage.getInsets();
        double width = mainPage.getWidth() - insets.getLeft() - insets.getRight();
        double height = mainPage.getHeight() - insets.getTop() - insets.getBottom();

        mainPage.setPrefTileHeight(width >= 1030 && height >= 440 ? height : -1);
    }
}
