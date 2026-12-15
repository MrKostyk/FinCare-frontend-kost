package com.fincarefrontend.audits;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import com.fincarefrontend.users.User;
import com.fincarefrontend.users.UserService;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.fincarefrontend.FinCareApp.*;

public class AuditsController {

    private static final int PAGE_SIZE = 100;

    private final AuditService auditService = Factory.INSTANCE.getAuditService();
    private final UserService userService = Factory.INSTANCE.getUserService();
    private final Map<Long, String> users = new HashMap<>();

    @FXML
    private TableView<Audit> table;

    @FXML
    private TableColumn<Audit, String> date;

    @FXML
    private TableColumn<Audit, String> user;

    @FXML
    private TableColumn<Audit, String> action;

    @FXML
    private TableColumn<Audit, String> entity;

    @FXML
    private TableColumn<Audit, String> description;

    @FXML
    private Button more;

    @FXML
    private Label message;

    private int page;

    @FXML
    private void initialize() {
        date.setCellValueFactory(c -> new ReadOnlyStringWrapper(AuditService.date(c.getValue())));
        user.setCellValueFactory(c -> new ReadOnlyStringWrapper(user(c.getValue())));
        action.setCellValueFactory(c -> new ReadOnlyStringWrapper(value(c.getValue().action())));
        entity.setCellValueFactory(c -> new ReadOnlyStringWrapper(entity(c.getValue())));
        description.setCellValueFactory(c -> new ReadOnlyStringWrapper(value(c.getValue().description())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label(Language.text("No audits yet")));
        more.setDisable(true);
        table.sceneProperty().addListener((obs, previous, scene) -> {
            if (scene != null) Platform.runLater(() -> {
                if (table.getScene() == scene && scene.getWindow() != null) load();
            });
        });
    }

    private void load() {
        more.setDisable(true);
        message.setText("");
        run(table, () -> new Snapshot(auditService.all(0), userService.all()), data -> {
            users.clear();
            for (User item : data.users()) {
                if (item.id() != null && item.email() != null) users.put(item.id(), item.email());
            }
            page = 0;
            table.getItems().setAll(data.audits());
            more.setDisable(data.audits().size() < PAGE_SIZE);
            message.setText(data.audits().isEmpty() ? Language.text("No audits yet") : "");
        });
    }

    @FXML
    private void loadMore() {
        int next = page + 1;

        more.setDisable(true);
        run(table, () -> auditService.all(next), audits -> {
            page = next;
            table.getItems().addAll(audits);
            more.setDisable(audits.size() < PAGE_SIZE);
        });
    }

    private String user(Audit audit) {
        Long id = audit.userId();

        if (id == null)
            return "—";

        return users.getOrDefault(id, "#" + id);
    }

    private String value(String text) {
        return text == null || text.isBlank() ? "—" : text.replace('_', ' ');
    }

    private String entity(Audit audit) {
        String type = audit.entityType();
        Long id = audit.entityId();

        if (type == null && id == null)
            return "—";

        if (type == null)
            return "#" + id;

        return id == null ? type : type + " #" + id;
    }

    private record Snapshot(List<Audit> audits, List<User> users) {
    }
}
