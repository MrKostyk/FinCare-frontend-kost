package com.fincarefrontend;

import com.fincarefrontend.accounts.Account;
import com.fincarefrontend.accounts.Money;
import com.fincarefrontend.transfers.Transfer;
import com.fincarefrontend.transfers.TransferService;
import com.fincarefrontend.users.AccountDetailsController;
import com.fincarefrontend.users.AdminAccountService;
import com.fincarefrontend.users.User;
import javafx.application.Platform;
import javafx.scene.Parent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class SceneTest {

    @Test
    void loadsEverySceneWithItsController() throws Exception {
        var finished = new CompletableFuture<Void>();
        Platform.startup(() -> {
            try {
                var customer = new User(1L, "test@example.org", "Test", "User",
                        User.Role.CUSTOMER, User.Status.ACTIVE, null);
                var account = new Account(1L, 1L, "SK123", Account.Currency.EUR,
                        new BigDecimal("12.50"), Account.Status.ACTIVE, null);

                FinCareApp.session.user = customer;
                FinCareApp.session.account = account;
                FinCareApp.session.accounts = List.of(account);
                FinCareApp.session.recipients = List.of();
                FinCareApp.session.transfers = List.of();

                var transfer = transfer("5E+2");

                assertEquals("500.00 EUR", TransferService.amount(transfer, FinCareApp.session));
                transfer = transfer("0.015");
                assertEquals("0.015 EUR", TransferService.amount(transfer, FinCareApp.session));

                FinCareApp.stage = new javafx.stage.Stage();
                FinCareApp.stage.setScene(new javafx.scene.Scene(
                        FinCareApp.loader("Workspace").load(), 1120, 710));

                String originalTitle = Language.bundle().getString("settings");

                for (int i = 0; i < 2; i++) {
                    FinCareApp.workspace.settings();

                    var pane = (javafx.scene.control.ScrollPane) FinCareApp.stage.getScene().lookup("#content");
                    var button = (javafx.scene.control.Button) pane.getContent().lookup("#languageButton");

                    button.fire();
                    assertEquals(i == 1, originalTitle.equals(Language.bundle().getString("settings")));
                }

                var loader = FinCareApp.loader("SendMoney");
                Parent popup = loader.load();
                var picker = (javafx.scene.control.ComboBox<?>) popup.lookup("#recipient");
                var form = popup.lookup("#form");

                assertTrue(form.isVisible() && form.isManaged());
                assertTrue(popup.lookup("#sendButton").isDisabled());
                assertNotNull(form.lookup("#iban"));
                picker.getSelectionModel().clearSelection();
                assertFalse(form.isManaged());
                picker.getSelectionModel().selectFirst();
                assertTrue(form.isManaged());
                FinCareApp.stage.close();

                for (String view : List.of("Login", "Register", "Workspace", "Home", "Receive", "History", "Settings",
                        "Admin", "Audits", "AccountDetails", "NewAccount", "SendMoney", "SaveRecipient", "TransferDetails")) {
                    Parent root = FinCareApp.loader(view).load();
                    assertNotNull(root, view);
                }

                assertEquals("10M", Money.compact(new BigDecimal("10000000")));
                assertEquals("100M", Money.compact(new BigDecimal("100000000")));
                Language.toggle();

                for (String view : List.of("Login", "Register", "Workspace", "Home", "Admin", "Audits", "AccountDetails",
                        "Settings", "SendMoney", "Receive", "History", "TransferDetails", "SaveRecipient", "NewAccount"))
                    assertNotNull(FinCareApp.loader(view).load());
                Language.toggle();

                for (int language = 0; language < 2; language++) {
                    checkLoginNotice();
                    checkAccountDialog();

                    for (int width : new int[]{400, 800, 1140, 1440}) {
                        Parent root = FinCareApp.loader("Workspace").load();

                        new javafx.scene.Scene(root, width, 700);
                        FinCareApp.workspace.page("Home");
                        root.applyCss();
                        root.layout();

                        var dashboard = (javafx.scene.layout.TilePane) root.lookup("#mainPage");

                        assertNotNull(dashboard);

                        if (width >= 1140) {
                            var list = (javafx.scene.control.ScrollPane) root.lookup("#accountList");
                            var actions = root.lookup("#accountActions").getBoundsInParent();
                            var profile = root.lookup("#profileRow").getBoundsInParent();

                            assertTrue(list.getHeight() > 250, "Account list should fill the sidebar");
                            assertTrue(actions.getMinY() >= list.getBoundsInParent().getMaxY());
                            assertTrue(profile.getMinY() - actions.getMaxY() <= 18);
                        }

                        for (var child : dashboard.getChildren()) {
                            assertTrue(child.getBoundsInParent().getMaxX() <= dashboard.getWidth() + 1,
                                    "Dashboard overflows at " + width);
                        }
                    }
                    Language.toggle();
                }
                finished.complete(null);
            } catch (Throwable failure) {
                finished.completeExceptionally(failure);
            }
        });
        try {
            finished.get(45, TimeUnit.SECONDS);
        } finally {
            Platform.exit();
        }
    }

    private static Transfer transfer(String sourceAmount) {
        return new Transfer(1L, Transfer.Type.TRANSFER, 1L, 2L,
                new BigDecimal(sourceAmount), null, null, Transfer.Status.COMPLETED,
                null, null, null);
    }

    private void checkLoginNotice() throws Exception {
        Parent login = FinCareApp.loader("Login").load();
        new javafx.scene.Scene(login, 440, 470);
        var notice = (javafx.scene.control.Label) login.lookup("#message");

        notice.setText(Language.text("Awaiting admin approval."));
        login.applyCss();
        login.layout();

        assertTrue(notice.getBoundsInParent().getMaxY() <= 470);
        assertTrue(notice.getHeight() >= notice.prefHeight(notice.getWidth()) - 1);
    }

    private void checkAccountDialog() throws Exception {
        var loader = FinCareApp.loader("AccountDetails");
        Parent popup = loader.load();
        AccountDetailsController controller = loader.getController();
        User client = FinCareApp.session.user;
        var entry = new AdminAccountService.Entry(27L, "EUR", Account.Status.ACTIVE,
                "FC1207771234567812345678", "EUR", "42.50", "");

        assertThrows(IllegalStateException.class, () -> controller.show(client, entry));

        FinCareApp.session.user = new User(2L, "admin@example.org", "Admin", "User",
                User.Role.ADMIN, User.Status.ACTIVE, null);
        try {
            controller.show(client, entry);
            assertEquals("27", ((javafx.scene.control.Label) popup.lookup("#accountId")).getText());
            assertEquals(entry.number(), ((javafx.scene.control.Label) popup.lookup("#number")).getText());
        } finally {
            FinCareApp.session.user = client;
        }
    }
}
