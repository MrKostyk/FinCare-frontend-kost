package com.fincarefrontend.accounts;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import javafx.scene.layout.TilePane;
import com.fincarefrontend.transfers.HistoryController;
import com.fincarefrontend.transfers.TransferService;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

import static com.fincarefrontend.FinCareApp.*;

public class HomeController {

    private final AccountDao accountDao = Factory.INSTANCE.getAccountDao();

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
        railName.setText(fullName());
        avatar.setText(fullName().strip().substring(0, 1));
        for (var item : accounts) {
            String iban = item.path("accountNumber").asText();
            String suffix = iban.length() > 4 ? " · •••• " + iban.substring(iban.length() - 4) : "";
            var button = new Button(item.path("currency").asText() + suffix);
            button.setMaxWidth(Double.MAX_VALUE);
            button.getStyleClass().add(item.equals(account) ? "primary" : "account-card");
            button.setOnAction(e -> workspace.select(item));
            accountCards.getChildren().add(button);
        }
        boolean active = account != null && account.path("status").asText().equals("ACTIVE");
        number.setText(account == null ? Language.text("Open your first account") : account.path("accountNumber").asText());
        balance.setText(account == null ? "" : Money.compact(account.path("balance").decimalValue()) + " " + account.path("currency").asText());
        if (account != null) balance.setTooltip(new Tooltip(account.path("balance").decimalValue().toPlainString() + " " + account.path("currency").asText()));
        accountStatus.setText(account == null ? "" : Language.text(account.path("status").asText()));
        sendButton.setDisable(!active);
        receiveButton.setDisable(account == null);
        boolean frozen = account != null && "FROZEN".equals(account.path("status").asText());
        freezeButton.setText(Language.text(frozen ? "Unfreeze account" : "Freeze account"));
        freezeButton.setDisable(!(active || frozen) || !adminRole());
        freezeButton.setVisible(adminRole());
        freezeButton.setManaged(adminRole());
        deleteButton.setDisable(account == null || account.path("status").asText().equals("CLOSED"));
        period.getItems().setAll(Language.text("Last 7 days"), Language.text("Last 30 days"), Language.text("Last 90 days"), Language.text("All time"));
        period.getSelectionModel().select(1);
        updateDashboard();
        TransferService.sorted().stream().limit(5).forEach(t -> {
            var row = new Hyperlink(TransferService.date(t) + "   " + TransferService.counterparty(t) + "   " + TransferService.amount(t));
            row.setWrapText(true);
            row.setOnAction(e -> HistoryController.open(t));
            recentRows.getChildren().add(row);
        });
        if (transfers.isEmpty()) recentRows.getChildren().add(new Label(Language.text("No transactions yet")));
    }

    @FXML
    private void updateDashboard() {
        if (period.getValue() == null) return;
        int days = switch (period.getSelectionModel().getSelectedIndex()) {
            case 0 -> 7;
            case 1 -> 30;
            case 2 -> 90;
            default -> 0;
        };
        var cutoff = LocalDate.now().minusDays(Math.max(0, days - 1)).atStartOfDay(ZoneId.systemDefault()).toInstant();
        Map<String, BigDecimal> sums = new LinkedHashMap<>();
        for (var t : transfers) {
            Instant created = TransferService.createdAt(t);
            if (account == null || t.path("senderAccountId").asLong() != account.path("id").asLong()
                    || !t.path("status").asText().equals("COMPLETED")
                    || (days > 0 && (created == null || created.isBefore(cutoff)))) continue;
            sums.merge(TransferService.counterparty(t), t.path("sourceAmount").decimalValue(), BigDecimal::add);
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
        dialog("NewAccount", c -> {
        });
    }

    @FXML
    private void sendFromMain() {
        dialog("SendMoney", c -> {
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
        dialog("Receive", c -> {
        });
    }

    @FXML
    private void freezeMain() {
        confirm("FROZEN".equals(account.path("status").asText()) ? "activate" : "freeze");
    }

    @FXML
    private void closeMain() {
        confirm("close");
    }

    private void confirm(String action) {
        var alert = new Alert(Alert.AlertType.CONFIRMATION, Language.text(switch (action) {
            case "activate" -> "Unfreeze account";
            case "freeze" -> "Freeze this account?";
            default -> "Close this account?";
        }) + "\n" + number.getText());
        alert.initOwner(stage);
        if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        long key = account.path("id").asLong();
        run(number, () -> accountDao.change(key, action), result -> workspace.refresh("Home"));
    }

    private void resizeTiles() {
        var insets = mainPage.getInsets();
        double width = mainPage.getWidth() - insets.getLeft() - insets.getRight();
        double height = mainPage.getHeight() - insets.getTop() - insets.getBottom();
        mainPage.setPrefTileHeight(width >= 1030 && height >= 440 ? height : -1);
    }
}
