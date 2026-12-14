package com.fincarefrontend.transfers;

import com.fincarefrontend.Factory;
import com.fincarefrontend.beneficiaries.BeneficiaryDao;
import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.Language;
import com.fincarefrontend.api.BankApi;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import static com.fincarefrontend.FinCareApp.*;

public class SaveRecipientController {

    private final BeneficiaryDao beneficiaryDao = Factory.INSTANCE.getBeneficiaryDao();

    @FXML
    private TextField iban;

    @FXML
    private TextField nickname;

    @FXML
    private Label feedback;
    private Consumer<JsonNode> onSaved;

    void prepare(long otherAccount) {
        iban.getParent().setStyle("-fx-padding: 20;");
        iban.setText(workspace.numbers.number(otherAccount));
        onSaved = saved -> {
            ((Stage) iban.getScene().getWindow()).close();
            workspace.page("History");
        };
    }

    void afterSave(Consumer<JsonNode> action) {
        onSaved = action;
    }

    static String normalize(String value) {
        return value.replaceAll("(?U)\\s+", "").toUpperCase(Locale.ROOT);
    }

    @FXML
    private void save() {
        String number = normalize(iban.getText());
        String name = nickname.getText().strip();
        if (!number.matches("[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}") || name.isBlank() || name.length() > 100) {
            feedback.setText(Language.text("Check the IBAN and nickname."));
            return;
        }
        if (accounts.stream().anyMatch(a -> number.equals(a.path("accountNumber").asText()))) {
            feedback.setText(Language.text("Use your own account from the list."));
            return;
        }
        if (recipients.stream().anyMatch(b -> number.equals(workspace.numbers.number(b.path("targetAccountId").asLong())))) {
            feedback.setText(Language.text("Recipient already saved."));
            return;
        }
        feedback.setText("");
        run(iban, () -> {
            try {
                return beneficiaryDao.save(number, name);
            } catch (BankApi.Failure error) {
                if (error.status == 400 || error.status == 404 || error.status == 409) return null;
                throw error;
            }
        }, saved -> {
            if (saved == null || saved.path("targetAccountId").asLong() <= 0) {
                feedback.setText(Language.text("Check the IBAN or recipient status."));
                return;
            }
            long target = saved.path("targetAccountId").asLong();
            workspace.numbers.remember(target, number);
            var updated = new ArrayList<>(recipients);
            updated.removeIf(item -> item.path("targetAccountId").asLong() == target);
            updated.add(saved);
            recipients = List.copyOf(updated);
            iban.clear();
            nickname.clear();
            onSaved.accept(saved);
        });
    }
}
