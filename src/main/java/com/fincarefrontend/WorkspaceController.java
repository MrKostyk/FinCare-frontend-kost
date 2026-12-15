package com.fincarefrontend;

import com.fincarefrontend.accounts.Account;
import com.fincarefrontend.accounts.AccountService;
import com.fincarefrontend.beneficiaries.Beneficiary;
import com.fincarefrontend.beneficiaries.BeneficiaryService;
import com.fincarefrontend.transfers.Transfer;
import com.fincarefrontend.transfers.TransferService;
import com.fincarefrontend.users.User;
import com.fincarefrontend.users.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.fincarefrontend.FinCareApp.*;

public class WorkspaceController {

    private final AccountService accountService = Factory.INSTANCE.getAccountService();
    private final UserService userService = Factory.INSTANCE.getUserService();
    private final TransferService transferService = Factory.INSTANCE.getTransferService();
    private final BeneficiaryService beneficiaryService = Factory.INSTANCE.getBeneficiaryService();

    @FXML
    private ScrollPane content;

    @FXML
    private Button adminNav;

    @FXML
    private Button auditsNav;

    private String currentPage = "Home";
    private final Map<Long, List<Transfer>> historyCache = new HashMap<>();

    @FXML
    private void initialize() {
        workspace = this;

        boolean admin = adminRole();

        adminNav.setVisible(admin);
        adminNav.setManaged(admin);
        auditsNav.setVisible(admin);
        auditsNav.setManaged(admin);
    }

    @FXML
    private void refreshCurrent() {
        refresh(currentPage);
    }

    public void refresh(String next) {
        long previous = session.account == null ? -1 : session.account.id();

        run(content, () -> {
            var all = accountService.load();
            var selected = all.stream()
                    .filter(account -> Objects.equals(account.id(), previous))
                    .findFirst()
                    .orElse(all.isEmpty() ? null : all.getFirst());
            var saved = beneficiaryService.load();
            var history = selected == null ? List.<Transfer>of() : transferService.load(selected.id());

            return new Snapshot(all, selected, saved, history, userService.profile());
        }, data -> {
            historyCache.clear();

            if (data.selected() != null)
                historyCache.put(data.selected().id(), data.history());

            session.user = data.profile();
            session.accounts = data.accounts();
            session.account = data.selected();
            session.recipients = data.saved();
            session.transfers = data.history();
            page(next);
        });
    }

    public void select(Account selected) {
        long key = selected.id();

        if (historyCache.containsKey(key)) {
            session.account = selected;
            session.transfers = historyCache.get(key);
            page("Home");
            return;
        }

        run(content, () -> transferService.load(selected.id()), data -> {
            session.account = selected;
            historyCache.put(key, data);
            session.transfers = data;
            page("Home");
        });
    }

    public void page(String name) {
        try {
            currentPage = name;
            content.setContent(loader(name).load());
        } catch (Exception error) {
            throw new IllegalStateException("Cannot load " + name, error);
        }
    }

    @FXML
    private void home() {
        page("Home");
    }

    @FXML
    private void history() {
        page("History");
    }

    @FXML
    public void settings() {
        page("Settings");
    }

    @FXML
    private void admin() {
        if (adminRole()) page("Admin");
    }

    @FXML
    private void audits() {
        if (adminRole()) page("Audits");
    }

    @FXML
    private void logout() {
        api.token = null;
        session.clear();
        workspace = null;
        screen("Login", 440, 455);
    }

    private record Snapshot(List<Account> accounts, Account selected, List<Beneficiary> saved,
                            List<Transfer> history, User profile) {
    }
}
