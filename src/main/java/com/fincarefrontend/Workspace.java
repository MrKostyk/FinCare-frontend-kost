package com.fincarefrontend;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.*;
import static com.fincarefrontend.FinCareApp.*;

public class Workspace {
    @FXML private ScrollPane content;
    @FXML private Button adminNav;

    @FXML private void initialize() {
        workspace = this;
        adminNav.setVisible(adminRole());
        adminNav.setManaged(adminRole());
    }

    public static List<JsonNode> rows(JsonNode array) {
        var list = new ArrayList<JsonNode>();
        array.forEach(list::add);
        return List.copyOf(list);
    }

    public void refresh(String next) {
        long previous = account == null ? -1 : account.path("id").asLong();
        run(content, () -> {
            var all = rows(api.get("accounts"));
            var selected = all.stream().filter(a -> a.path("id").asLong() == previous).findFirst().orElse(all.isEmpty() ? null : all.getFirst());
            var saved = rows(api.get("beneficiaries"));
            var history = selected == null ? List.<JsonNode>of() : rows(api.get("transfers/account/" + selected.path("id").asLong()));
            return new Snapshot(all, selected, saved, history);
        }, data -> {
            accounts = data.accounts();
            account = data.selected();
            recipients = data.saved();
            transfers = data.history();
            page(next);
        });
    }

    private record Snapshot(List<JsonNode> accounts, JsonNode selected, List<JsonNode> saved, List<JsonNode> history) {}

    public void select(JsonNode selected) {
        run(content, () -> rows(api.get("transfers/account/" + selected.path("id").asLong())), data -> {
            account = selected;
            transfers = data;
            page("Home");
        });
    }

    public void page(String name) {
        try {
            content.setContent(loader(name).load());
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load " + name, e);
        }
    }

    @FXML private void home() { refresh("Home"); }
    @FXML private void history() { refresh("History"); }
    @FXML public void settings() { page("Settings"); }
    @FXML private void admin() { if (adminRole()) page("Admin"); }
    @FXML private void logout() {
        api.token = null;
        user = account = null;
        accounts = recipients = transfers = List.of();
        workspace = null;
        screen("Login", 440, 455);
    }
}
