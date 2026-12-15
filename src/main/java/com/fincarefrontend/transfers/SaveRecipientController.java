package com.fincarefrontend.transfers;

import com.fincarefrontend.Factory;
import com.fincarefrontend.Language;
import com.fincarefrontend.beneficiaries.Beneficiary;
import com.fincarefrontend.beneficiaries.BeneficiaryService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import static com.fincarefrontend.FinCareApp.*;

public class SaveRecipientController {

    private final BeneficiaryService beneficiaryService = Factory.INSTANCE.getBeneficiaryService();

    @FXML
    private TextField iban;

    @FXML
    private TextField nickname;

    @FXML
    private Label feedback;

    private Consumer<Beneficiary> onSaved;

    void prepare(long otherAccount) {
        iban.getParent().setStyle("-fx-padding: 20;");
        iban.setText(session.numbers.number(otherAccount));
        onSaved = saved -> {
            ((Stage) iban.getScene().getWindow()).close();
            workspace.page("History");
        };
    }

    void afterSave(Consumer<Beneficiary> action) {
        onSaved = action;
    }

    @FXML
    private void save() {
        String number;

        try {
            number = beneficiaryService.validate(iban.getText(), nickname.getText(),
                    session.accounts, session.recipients, session.numbers);
        } catch (IllegalArgumentException error) {
            feedback.setText(Language.text(error.getMessage()));
            return;
        }

        String name = nickname.getText().strip();

        feedback.setText("");
        run(iban, () -> beneficiaryService.save(number, name), saved -> {
            Long target = saved == null ? null : saved.targetAccountId();

            if (target == null || target <= 0) {
                feedback.setText(Language.text("Check the IBAN or recipient status."));
                return;
            }

            session.numbers.remember(target, number);

            var updated = new ArrayList<>(session.recipients);

            updated.removeIf(item -> Objects.equals(item.targetAccountId(), target));
            updated.add(saved);
            session.recipients = List.copyOf(updated);
            iban.clear();
            nickname.clear();
            onSaved.accept(saved);
        });
    }
}
