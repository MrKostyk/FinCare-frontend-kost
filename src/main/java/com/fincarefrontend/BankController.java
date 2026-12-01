package com.fincarefrontend;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

public class BankController {
    private final BankService bank;
    private final ObservableList<Account> accounts = FXCollections.observableArrayList();
    private final ObservableList<Transfer> transfers = FXCollections.observableArrayList();
    private final ObservableList<Beneficiary> beneficiaries = FXCollections.observableArrayList();
    private final ObservableList<TransferRecipient> recipients = FXCollections.observableArrayList();
    private final String[] colors = {"#1268ef", "#42a5eb", "#36bfae", "#a56be8", "#ffac59", "#1268ef", "#42a5eb", "#36bfae"};
    private User user;
    private Account selectedAccount;
    private boolean refreshing;

    @FXML private StackPane root;
    @FXML private VBox auth, loginPage, registrationPage, workspace, accountCards, recentRows, legend;
    @FXML private HBox mainPage;
    @FXML private VBox accountsPage, transferPage, exchangePage, historyPage, beneficiariesPage, profilePage, adminPage;
    @FXML private Button mainNav, accountsNav, transferNav, exchangeNav, historyNav, beneficiariesNav, profileNav, adminNav;
    @FXML private Button sendButton, receiveButton, freezeButton, deleteButton, sessionButton;
    @FXML private Region emptyChart;
    @FXML private TextField email, firstName, lastName, registerEmail, transferAmount, reference, exchangeAmount, recipientNumber, recipientName;
    @FXML private PasswordField password, registerPassword;
    @FXML private Label authMessage, message, avatar, railName, balance, accountStatus, chartTotal, freezeTitle, freezeDescription;
    @FXML private Label transferQuote, exchangeQuote, exchangeRate, profileName, profileEmail, profileStatus;
    @FXML private ComboBox<Account> mainAccount, transferFrom, exchangeFrom, exchangeTo;
    @FXML private ComboBox<TransferRecipient> transferTo;
    @FXML private ComboBox<Currency> newCurrency;
    @FXML private ComboBox<String> period;
    @FXML private PieChart chart;
    @FXML private TableView<Account> accountsTable;
    @FXML private TableView<Transfer> historyTable;
    @FXML private TableView<Beneficiary> beneficiariesTable;
    @FXML private TableView<User> usersTable;

    // A choice in the transfer form, not a saved beneficiary or a server entity.
    private static class TransferRecipient {
        private final long accountId;
        private final String name;
        private final String accountNumber;
        private final Currency currency;

        TransferRecipient(long accountId, String name, String accountNumber, Currency currency) {
            this.accountId = accountId;
            this.name = name;
            this.accountNumber = accountNumber;
            this.currency = currency;
        }
        @Override public String toString() {
            return name + (accountNumber == null ? "" : " | " + accountNumber);
        }
    }

    public BankController(BankService bank) { this.bank = bank; }

    @FXML private void initialize() {
        newCurrency.setItems(FXCollections.observableArrayList(Currency.values()));
        mainAccount.setItems(accounts);
        transferFrom.setItems(accounts);
        transferTo.setItems(recipients);
        exchangeFrom.setItems(accounts);
        exchangeTo.setItems(accounts);
        period.setItems(FXCollections.observableArrayList("This month", "All time"));
        period.setValue("This month");
        accountsTable.setItems(accounts);
        historyTable.setItems(transfers);
        beneficiariesTable.setItems(beneficiaries);
        column(accountsTable, "Account number", "accountNumber", 250);
        column(accountsTable, "Currency", "currency", 130);
        column(accountsTable, "Balance", "balance", 220);
        column(accountsTable, "Status", "status", 150);
        column(historyTable, "Date", "createdAt", 215);
        column(historyTable, "Type", "type", 110);
        column(historyTable, "Sender ID", "senderAccountId", 85);
        column(historyTable, "Recipient ID", "recipientAccountId", 95);
        column(historyTable, "Sent", "sourceAmount", 105);
        column(historyTable, "Currency", "sourceCurrency", 85);
        column(historyTable, "Received", "destinationAmount", 105);
        column(historyTable, "Currency", "destinationCurrency", 85);
        column(historyTable, "Reference", "referenceMessage", 160);
        column(historyTable, "Status", "status", 110);
        column(beneficiariesTable, "Name", "nickname", 300);
        column(beneficiariesTable, "Account number", "accountNumber", 280);
        column(beneficiariesTable, "Currency", "currency", 130);
        column(usersTable, "ID", "id", 80);
        column(usersTable, "Name", "fullName", 220);
        column(usersTable, "Email", "email", 270);
        column(usersTable, "Role", "role", 140);
        column(usersTable, "Status", "status", 140);
        transferFrom.setOnAction(event -> transferQuote.setText("—"));
        transferTo.setOnAction(event -> transferQuote.setText("—"));
        transferAmount.textProperty().addListener((observable, oldValue, newValue) -> transferQuote.setText("—"));
        exchangeFrom.setOnAction(event -> clearExchange());
        exchangeTo.setOnAction(event -> clearExchange());
        exchangeAmount.textProperty().addListener((observable, oldValue, newValue) -> clearExchange());
        showLogin();
    }

    private <T> void column(TableView<T> table, String title, String property, double width) {
        TableColumn<T, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }
    private void visible(Node node, boolean show) { node.setVisible(show); node.setManaged(show); }
    @FXML private void showLogin() { visible(auth, true); visible(workspace, false); visible(loginPage, true); visible(registrationPage, false); authMessage.setText(""); }
    @FXML private void viewInterface() {
        user = null;
        selectedAccount = null;
        accounts.clear(); transfers.clear(); beneficiaries.clear(); recipients.clear();
        usersTable.getItems().clear();
        mainAccount.setValue(null);
        avatar.setText("—"); railName.setText("—");
        profileName.setText("—"); profileEmail.setText("—"); profileStatus.setText("—");
        sessionButton.setText("Sign in");
        visible(adminNav, false);
        visible(auth, false); visible(workspace, true);
        showMain();
    }
    @FXML private void showRegistration() { visible(loginPage, false); visible(registrationPage, true); authMessage.setText(""); }
    @FXML private void login() {
        try {
            user = bank.login(email.getText(), password.getText());
            password.clear();
            sessionButton.setText("Sign out");
            railName.setText(user.getFullName());
            String initials = initial(user.getFirstName()) + initial(user.getLastName());
            avatar.setText(initials.isEmpty() ? "—" : initials);
            profileName.setText(user.getFullName()); profileEmail.setText(user.getEmail()); profileStatus.setText(user.getStatus());
            visible(adminNav, "ADMIN".equals(user.getRole()));
            selectedAccount = null;
            refresh();
            visible(auth, false); visible(workspace, true); showMain();
        } catch (RuntimeException e) { authMessage.setText(e.getMessage()); }
    }
    @FXML private void register() {
        try {
            bank.register(firstName.getText(), lastName.getText(), registerEmail.getText(), registerPassword.getText());
            email.setText(registerEmail.getText()); registerPassword.clear(); showLogin(); authMessage.setText("Profile created. Sign in to continue.");
        } catch (RuntimeException e) { authMessage.setText(e.getMessage()); }
    }
    @FXML private void logout() { if (user != null) bank.logout(); user = null; selectedAccount = null; accounts.clear(); transfers.clear(); beneficiaries.clear(); recipients.clear(); usersTable.getItems().clear(); password.clear(); showLogin(); }

    private void refresh() {
        long id = selectedAccount == null ? -1 : selectedAccount.getId();
        refreshing = true;
        try {
            accounts.setAll(bank.accounts()); transfers.setAll(bank.transfers()); beneficiaries.setAll(bank.beneficiaries());
            recipients.clear();
            for (Account a : accounts) {
                recipients.add(new TransferRecipient(a.getId(), accountName(a), a.getAccountNumber(), a.getCurrency()));
            }
            for (Beneficiary b : beneficiaries) {
                recipients.add(new TransferRecipient(b.getRecipientAccountId(), text(b.getNickname()), b.getAccountNumber(), b.getCurrency()));
            }
            selectedAccount = null;
            for (Account a : accounts) if (a.getId() == id) selectedAccount = a;
            if (selectedAccount == null && !accounts.isEmpty()) selectedAccount = accounts.get(0);
            mainAccount.setValue(selectedAccount);
            accountsTable.refresh(); historyTable.refresh(); beneficiariesTable.refresh();
        } finally { refreshing = false; }
        updateDashboard();
    }
    private void page(Node page, Button active) {
        for (Node node : new Node[]{mainPage, accountsPage, transferPage, exchangePage, historyPage, beneficiariesPage, profilePage, adminPage}) visible(node, node == page);
        for (Button nav : new Button[]{mainNav, accountsNav, transferNav, exchangeNav, historyNav, beneficiariesNav, profileNav, adminNav}) {
            nav.getStyleClass().remove("selected"); if (nav == active) nav.getStyleClass().add("selected");
        }
        message.setText("");
    }
    @FXML private void showMain() { page(mainPage, mainNav); updateDashboard(); }
    @FXML private void showAccounts() { page(accountsPage, accountsNav); if (selectedAccount != null) accountsTable.getSelectionModel().select(selectedAccount); }
    @FXML private void showHistory() { page(historyPage, historyNav); }
    @FXML private void showBeneficiaries() { page(beneficiariesPage, beneficiariesNav); }
    @FXML private void showProfile() { page(profilePage, profileNav); }
    @FXML private void showAdmin() { try { usersTable.setItems(FXCollections.observableArrayList(bank.users())); page(adminPage, adminNav); } catch (RuntimeException e) { message.setText(e.getMessage()); } }

    private String text(String value) { return value == null || value.isBlank() ? "—" : value; }
    private String initial(String value) { return value == null || value.isBlank() ? "" : value.trim().substring(0, 1); }
    private String symbol(Currency currency) { if (currency == null) return "—"; switch (currency) { case EUR: return "€"; case USD: return "$"; default: return "₴"; } }
    private String money(BigDecimal value, Currency currency) { if (value == null || currency == null) return "—"; return symbol(currency) + String.format(java.util.Locale.US, "%,.2f", value); }
    private String accountName(Account a) { return a.getCurrency() == null ? "Account" : a.getCurrency() + " account"; }
    private String recipientLabel(long id) {
        for (Beneficiary b : beneficiaries) if (b.getRecipientAccountId() == id) return text(b.getNickname());
        for (Account a : accounts) if (a.getId() == id) return accountName(a);
        return "Account #" + id;
    }
    @FXML private void selectAccount() { if (!refreshing) { selectedAccount = mainAccount.getValue(); updateDashboard(); } }
    @FXML private void updateDashboard() {
        if (refreshing) return;
        accountCards.getChildren().clear(); recentRows.getChildren().clear(); legend.getChildren().clear(); chart.getData().clear();
        for (Account a : accounts) {
            Label icon = new Label(symbol(a.getCurrency())); icon.getStyleClass().add("currency-icon");
            Label name = new Label(accountName(a)); name.getStyleClass().add("strong");
            Label amount = new Label(money(a.getBalance(), a.getCurrency()));
            VBox content = new VBox(6, icon, name, amount);
            Button card = new Button(); card.setGraphic(content); card.setMaxWidth(Double.MAX_VALUE); card.getStyleClass().add("account-card");
            if (selectedAccount != null && a.getId() == selectedAccount.getId()) card.getStyleClass().add("selected");
            card.setOnAction(event -> { mainAccount.setValue(a); });
            accountCards.getChildren().add(card);
        }
        boolean missing = selectedAccount == null;
        boolean active = !missing && "ACTIVE".equals(selectedAccount.getStatus());
        boolean frozen = !missing && "FROZEN".equals(selectedAccount.getStatus());
        sendButton.setDisable(!active); receiveButton.setDisable(missing); freezeButton.setDisable(!active && !frozen); deleteButton.setDisable(missing);
        visible(emptyChart, true);
        if (missing) {
            Label accountPlaceholder = new Label("No accounts");
            accountPlaceholder.getStyleClass().add("muted");
            accountCards.getChildren().add(accountPlaceholder);
            balance.setText("—");
            accountStatus.setText("No account selected");
            accountStatus.setStyle("-fx-text-fill: #66768b;");
            chartTotal.setText("—");
            freezeTitle.setText("Freeze Account");
            freezeDescription.setText("Temporarily block all transactions on this account.");
            recentRows.getChildren().add(new Label("No transactions yet."));
            legend.getChildren().add(new Label("No data available."));
            return;
        }
        balance.setText(money(selectedAccount.getBalance(), selectedAccount.getCurrency()));
        accountStatus.setText((active ? "● Active" : frozen ? "● Frozen" : text(selectedAccount.getStatus())) + "  ·  " + text(selectedAccount.getAccountNumber()));
        accountStatus.setStyle(active ? "-fx-text-fill: #168569;" : "-fx-text-fill: #b66c1e;");
        freezeTitle.setText(frozen ? "Unfreeze Account" : "Freeze Account");
        freezeDescription.setText(frozen ? "Enable transactions on this account again." : "Temporarily block transactions on this account.");
        DashboardModel model = new DashboardModel(selectedAccount, transfers);
        for (Transfer t : model.recent()) {
            boolean incoming = t.getRecipientAccountId() == selectedAccount.getId();
            Label icon = new Label(incoming ? "↓" : "↑"); icon.getStyleClass().add("transaction-icon"); if (incoming) icon.getStyleClass().add("incoming");
            Label name = new Label(recipientLabel(incoming ? t.getSenderAccountId() : t.getRecipientAccountId())); name.getStyleClass().add("strong");
            String date = text(t.getCreatedAt()).replace('T', ' '); if (date.length() > 16) date = date.substring(0, 16);
            Label subtitle = new Label(date); subtitle.getStyleClass().add("muted");
            VBox detail = new VBox(4, name, subtitle);
            Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
            BigDecimal transactionAmount = incoming ? t.getDestinationAmount() : t.getSourceAmount();
            Label amount = new Label(transactionAmount == null ? "—" : (incoming ? "+ " : "− ") + money(transactionAmount, selectedAccount.getCurrency())); amount.getStyleClass().add(incoming ? "incoming-amount" : "strong");
            HBox row = new HBox(12, icon, detail, spacer, amount); row.setAlignment(Pos.CENTER_LEFT); row.getStyleClass().add("transaction-row"); recentRows.getChildren().add(row);
        }
        if (recentRows.getChildren().isEmpty()) recentRows.getChildren().add(new Label("No transactions yet."));
        Map<Long, BigDecimal> amounts = model.outgoing("This month".equals(period.getValue()));
        BigDecimal total = BigDecimal.ZERO; for (BigDecimal value : amounts.values()) total = total.add(value);
        chartTotal.setText(amounts.isEmpty() ? "—" : money(total, selectedAccount.getCurrency()));
        visible(emptyChart, amounts.isEmpty());
        int index = 0;
        for (Map.Entry<Long, BigDecimal> entry : amounts.entrySet()) {
            String name = recipientLabel(entry.getKey());
            chart.getData().add(new PieChart.Data(name, entry.getValue().doubleValue()));
            Label dot = new Label("●"); dot.setStyle("-fx-text-fill: " + colors[index % colors.length] + "; -fx-font-size: 16px;");
            Label title = new Label(name); title.getStyleClass().add("strong"); title.setWrapText(true);
            Label value = new Label(money(entry.getValue(), selectedAccount.getCurrency())); value.getStyleClass().add("muted");
            VBox details = new VBox(3, title, value); HBox.setHgrow(details, Priority.ALWAYS);
            Label percent = new Label(entry.getValue().multiply(BigDecimal.valueOf(100)).divide(total, 0, RoundingMode.HALF_UP) + "%"); percent.getStyleClass().add("muted");
            HBox row = new HBox(8, dot, details, percent); row.setAlignment(Pos.CENTER_LEFT); legend.getChildren().add(row); index++;
        }
        if (amounts.isEmpty()) legend.getChildren().add(new Label("No outgoing transfers."));
    }

    private void action(Runnable operation, String success) { try { if (user == null) throw new IllegalStateException("Sign in when the bank service is available."); operation.run(); refresh(); message.setText(success); } catch (RuntimeException e) { message.setText(e instanceof NumberFormatException ? "Enter a valid amount." : e.getMessage()); } }
    private boolean confirm(String text) { Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.OK, ButtonType.CANCEL); alert.setHeaderText(null); return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK; }
    private Account tableAccount() { Account a = accountsTable.getSelectionModel().getSelectedItem(); if (a == null) throw new IllegalArgumentException("Select an account."); return a; }
    @FXML private void openAccount() { action(() -> { if (newCurrency.getValue() == null) throw new IllegalArgumentException("Choose a currency."); bank.openAccount(newCurrency.getValue()); }, "Account opened."); }
    @FXML private void freezeSelected() { action(() -> bank.setAccountStatus(tableAccount().getId(), "FROZEN"), "Account frozen."); }
    @FXML private void unfreezeSelected() { action(() -> bank.setAccountStatus(tableAccount().getId(), "ACTIVE"), "Account activated."); }
    @FXML private void closeSelected() { action(() -> { Account a = tableAccount(); if (!confirm("Close " + a.getAccountNumber() + "?")) throw new IllegalArgumentException("Cancelled."); bank.closeAccount(a.getId()); }, "Account closed."); }
    @FXML private void freezeMain() { if (selectedAccount != null) action(() -> bank.setAccountStatus(selectedAccount.getId(), "ACTIVE".equals(selectedAccount.getStatus()) ? "FROZEN" : "ACTIVE"), "Account status updated."); }
    @FXML private void closeMain() { if (selectedAccount != null && confirm("Close " + selectedAccount.getAccountNumber() + "?")) action(() -> bank.closeAccount(selectedAccount.getId()), "Account closed."); }
    @FXML private void receive() { if (selectedAccount == null) return; Alert alert = new Alert(Alert.AlertType.INFORMATION); alert.setTitle("Receive money"); alert.setHeaderText("Your account details"); alert.setContentText(user.getFullName() + "\nAccount number: " + selectedAccount.getAccountNumber() + "\nCurrency: " + selectedAccount.getCurrency()); alert.showAndWait(); }
    @FXML private void addRecipient() { action(() -> { bank.addBeneficiary(recipientNumber.getText(), recipientName.getText()); recipientName.clear(); recipientNumber.clear(); }, "Recipient saved."); }
    @FXML private void removeRecipient() { action(() -> { Beneficiary b = beneficiariesTable.getSelectionModel().getSelectedItem(); if (b == null) throw new IllegalArgumentException("Select a recipient."); bank.removeBeneficiary(b.getId()); }, "Recipient removed."); }
    @FXML private void deleteProfile() { if (user == null) { message.setText("Bank service is not connected."); return; } if (confirm("Delete your profile?")) { try { bank.deleteProfile(); logout(); authMessage.setText("Profile deleted."); } catch (RuntimeException e) { message.setText(e.getMessage()); } } }

    @FXML private void showTransfer() { page(transferPage, transferNav); transferFrom.setValue(selectedAccount); transferTo.setValue(null); transferAmount.clear(); reference.clear(); transferQuote.setText("—"); }
    @FXML private void sendFromMain() { showTransfer(); }
    private BigDecimal positiveAmount(String input) {
        BigDecimal value = new BigDecimal(input.trim());
        if (value.signum() <= 0) throw new IllegalArgumentException("Enter a positive amount.");
        if (value.stripTrailingZeros().scale() > 2) throw new IllegalArgumentException("Use at most two decimal places.");
        return value;
    }
    private BigDecimal transferValue() {
        Account from = transferFrom.getValue();
        TransferRecipient to = transferTo.getValue();
        if (from == null || to == null) throw new IllegalArgumentException("Choose the source and recipient.");
        if (from.getId() == to.accountId) throw new IllegalArgumentException("Choose different accounts.");
        return positiveAmount(transferAmount.getText());
    }
    @FXML private void previewTransfer() {
        try { BigDecimal amount = transferValue(); BigDecimal result = bank.quote(transferFrom.getValue().getId(), transferTo.getValue().accountId, amount); transferQuote.setText(money(result, transferTo.getValue().currency)); message.setText(""); }
        catch (RuntimeException e) { message.setText(e instanceof NumberFormatException ? "Enter a valid amount." : e.getMessage()); }
    }
    @FXML private void confirmTransfer() { action(() -> { BigDecimal amount = transferValue(); Account from = transferFrom.getValue(); TransferRecipient to = transferTo.getValue(); BigDecimal result = bank.quote(from.getId(), to.accountId, amount); if (!confirm("Send " + money(amount, from.getCurrency()) + " to " + to.name + "?\nRecipient receives " + money(result, to.currency))) throw new IllegalArgumentException("Cancelled."); bank.transfer(from.getId(), to.accountId, amount, reference.getText()); transferAmount.clear(); reference.clear(); }, "Transfer completed."); }
    @FXML private void showExchange() { page(exchangePage, exchangeNav); exchangeFrom.setValue(selectedAccount); exchangeTo.setValue(null); exchangeAmount.clear(); clearExchange(); }
    private void clearExchange() { exchangeQuote.setText("—"); exchangeRate.setText("Exchange rate: —"); }
    @FXML private void swap() { Account from = exchangeFrom.getValue(); exchangeFrom.setValue(exchangeTo.getValue()); exchangeTo.setValue(from); clearExchange(); }
    private BigDecimal exchangeValue() { Account from = exchangeFrom.getValue(), to = exchangeTo.getValue(); if (from == null || to == null || from.getCurrency() == null || to.getCurrency() == null || from.getCurrency() == to.getCurrency()) throw new IllegalArgumentException("Choose two accounts with different currencies."); return positiveAmount(exchangeAmount.getText()); }
    @FXML private void previewExchange() {
        try { BigDecimal amount = exchangeValue(); Account from = exchangeFrom.getValue(), to = exchangeTo.getValue(); BigDecimal result = bank.quote(from.getId(), to.getId(), amount); exchangeQuote.setText(money(result, to.getCurrency())); exchangeRate.setText("Effective rate: 1 " + from.getCurrency() + " ≈ " + result.divide(amount, 4, RoundingMode.HALF_UP) + " " + to.getCurrency()); message.setText(""); }
        catch (RuntimeException e) { message.setText(e instanceof NumberFormatException ? "Enter a valid amount." : e.getMessage()); }
    }
    @FXML private void confirmExchange() { action(() -> { BigDecimal amount = exchangeValue(); Account from = exchangeFrom.getValue(), to = exchangeTo.getValue(); BigDecimal result = bank.quote(from.getId(), to.getId(), amount); if (!confirm("Exchange " + money(amount, from.getCurrency()) + " for " + money(result, to.getCurrency()) + "?")) throw new IllegalArgumentException("Cancelled."); bank.transfer(from.getId(), to.getId(), amount, "Currency exchange"); exchangeAmount.clear(); }, "Exchange completed."); }
}
