package com.fincarefrontend.transfers;

import com.fincarefrontend.api.RecipientsFetcher;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Map;

import static com.fincarefrontend.FinCareApp.*;

public class SaveRecipient {
    private long accountId;
    @FXML
    private TextField nickname;
    @FXML
    private Label message;

    public void prepare(long id, String proposedName) {
        accountId = id;
        nickname.setText(proposedName);
    }

    @FXML
    private void save() {
        if (nickname.getText().isBlank()) {
            message.setText(com.fincarefrontend.Language.text("Enter a nickname."));
            return;
        }
        var body = Map.of("targetAccountId", accountId, "nickname", nickname.getText().strip());
        run(nickname, () -> RecipientsFetcher.save(body), result -> {
            done();
            workspace.refresh("History");
        });
    }

    @FXML
    private void done() {
        ((Stage) nickname.getScene().getWindow()).close();
    }
}
