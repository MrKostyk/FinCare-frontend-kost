package com.fincarefrontend;

import com.fincarefrontend.accounts.AccountDao;
import com.fincarefrontend.beneficiaries.BeneficiaryDao;
import com.fincarefrontend.transfers.TransferDao;
import com.fincarefrontend.users.UserDao;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.transfers.RecipientNumbers;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.*;

import static com.fincarefrontend.FinCareApp.*;

public class WorkspaceController {

    private final AccountDao accountDao = Factory.INSTANCE.getAccountDao();
    private final UserDao userDao = Factory.INSTANCE.getUserDao();
    private final TransferDao transferDao = Factory.INSTANCE.getTransferDao();
    private final BeneficiaryDao beneficiaryDao = Factory.INSTANCE.getBeneficiaryDao();

    @FXML
    private ScrollPane content;

    @FXML
    private Button adminNav;

    @FXML
    private void initialize() {
        workspace = this;
        adminNav.setVisible(adminRole());
        adminNav.setManaged(adminRole());
    }

    @FXML
    private void refreshCurrent() {
        refresh(currentPage);
    }

    public RecipientNumbers numbers =
            new RecipientNumbers();

    private String currentPage = "Home";
    private final Map<Long, List<JsonNode>> historyCache = new HashMap<>();

    public void refresh(String next) {
        long previous = account == null ? -1 : account.path("id").asLong();
        run(content, () -> {
            var all = accountDao.load();
            var selected = all.stream().filter(a -> a.path("id").asLong() == previous).findFirst().orElse(all.isEmpty() ? null : all.getFirst());
            var saved = beneficiaryDao.load();
            var history = selected == null ? List.<JsonNode>of() : transferDao.load(selected.path("id").asLong());
            return new Snapshot(all, selected, saved, history, userDao.profile());
        }, data -> {
            historyCache.clear();
            if (data.selected() != null) historyCache.put(data.selected().path("id").asLong(), data.history());
            user = data.profile();
            accounts = data.accounts();
            account = data.selected();
            recipients = data.saved();
            transfers = data.history();
            page(next);
        });
    }

    private record Snapshot(List<JsonNode> accounts, JsonNode selected, List<JsonNode> saved, List<JsonNode> history,
                            JsonNode profile) {
    }

    public void select(JsonNode selected) {
        long key = selected.path("id").asLong();
        if (historyCache.containsKey(key)) {
            account = selected;
            transfers = historyCache.get(key);
            page("Home");
            return;
        }
        run(content, () -> transferDao.load(selected.path("id").asLong()), data -> {
            account = selected;
            historyCache.put(key, data);
            transfers = data;
            page("Home");
        });
    }

    public void page(String name) {
        try {
            currentPage = name;
            content.setContent(loader(name).load());
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load " + name, e);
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
    private void logout() {
        api.token = null;
        user = account = null;
        accounts = recipients = transfers = List.of();
        workspace = null;
        screen("Login", 440, 455);
    }
}
