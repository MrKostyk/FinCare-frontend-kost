package com.fincarefrontend.accounts;

import com.fincarefrontend.transfers.History;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static com.fincarefrontend.FinCareApp.*;

public class Home {
    @FXML private VBox accountCards, recentRows, legend;
    @FXML private Label avatar, railName, number, balance, accountStatus, chartTotal, freezeDescription;
    @FXML private Button sendButton, receiveButton, freezeButton, deleteButton;
    @FXML private ComboBox<String> period;
    @FXML private PieChart chart;

    @FXML private void initialize() {
        railName.setText(fullName());
        avatar.setText(fullName().strip().substring(0, 1));
        for (var item : accounts) {
            var button = new Button(item.path("currency").asText() + "\n" + item.path("balance").asText());
            button.setMaxWidth(Double.MAX_VALUE);
            button.getStyleClass().add(item.equals(account) ? "primary" : "account-card");
            button.setOnAction(e -> workspace.select(item));
            accountCards.getChildren().add(button);
        }
        boolean active = account != null && account.path("status").asText().equals("ACTIVE");
        number.setText(account == null ? "Open your first account" : account.path("accountNumber").asText());
        balance.setText(account == null ? "" : account.path("balance").asText() + " " + account.path("currency").asText());
        accountStatus.setText(account == null ? "" : account.path("status").asText());
        sendButton.setDisable(!active);
        receiveButton.setDisable(account == null);
        freezeButton.setDisable(!active || !adminRole());
        if (!adminRole()) freezeDescription.setText("Contact an administrator to freeze this account.");
        deleteButton.setDisable(account == null || account.path("status").asText().equals("CLOSED"));
        period.getItems().setAll("Last 7 days", "Last 30 days", "Last 90 days", "All time");
        period.getSelectionModel().select(1);
        updateDashboard();
        History.sorted().stream().limit(5).forEach(t -> {
            var row = new Hyperlink(History.date(t) + "   " + History.counterparty(t) + "   " + History.amount(t));
            row.setOnAction(e -> History.open(t));
            recentRows.getChildren().add(row);
        });
        if (transfers.isEmpty()) recentRows.getChildren().add(new Label("No transactions yet"));
    }

    @FXML private void updateDashboard() {
        if (period.getValue() == null) return;
        int days = switch (period.getValue()) {
            case "Last 7 days" -> 7;
            case "Last 30 days" -> 30;
            case "Last 90 days" -> 90;
            default -> 0;
        };
        var cutoff = LocalDate.now().minusDays(Math.max(0, days - 1)).atStartOfDay(ZoneId.systemDefault()).toInstant();
        Map<String,BigDecimal> sums = new LinkedHashMap<>();
        for (var t : transfers) {
            if (account == null || t.path("senderAccountId").asLong() != account.path("id").asLong()
                    || !t.path("status").asText().equals("COMPLETED")
                    || (days > 0 && Instant.parse(t.path("createdAt").asText()).isBefore(cutoff))) continue;
            sums.merge(History.counterparty(t), t.path("sourceAmount").decimalValue(), BigDecimal::add);
        }
        chart.getData().clear();
        legend.getChildren().clear();
        sums.forEach((name, value) -> {
            chart.getData().add(new PieChart.Data(name, value.doubleValue()));
            legend.getChildren().add(new Label(name + "   " + value.toPlainString()));
        });
        chartTotal.setText(sums.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add).toPlainString());
    }

    @FXML private void newAccount() { dialog("NewAccount", c -> {}); }
    @FXML private void sendFromMain() { dialog("SendMoney", c -> {}); }
    @FXML private void showProfile() { workspace.settings(); }
    @FXML private void showHistory() { workspace.page("History"); }
    @FXML private void receive() {
        dialog("Receive", c -> {});
    }

    @FXML private void freezeMain() { confirm("freeze"); }
    @FXML private void closeMain() { confirm("close"); }
    private void confirm(String action) {
        var alert = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to " + action + " account " + number.getText() + "?");
        alert.initOwner(stage);
        if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        String path = "accounts/" + account.path("id").asLong() + "/" + action;
        run(number, () -> api.request("PATCH", path, null), result -> workspace.refresh("Home"));
    }
}
