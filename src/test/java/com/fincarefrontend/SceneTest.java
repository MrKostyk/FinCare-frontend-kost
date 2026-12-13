package com.fincarefrontend;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import javafx.scene.Parent;

import java.util.List;
import java.util.concurrent.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SceneTest {
    @Test
    void loadsEverySceneWithItsController() throws Exception {
        var finished = new CompletableFuture<Void>();
        Platform.startup(() -> {
            try {
                var json = new ObjectMapper();
                FinCareApp.user = json.readTree("{\"firstName\":\"Test\",\"lastName\":\"User\",\"role\":\"CUSTOMER\"}");
                FinCareApp.account = json.readTree("{\"id\":1,\"currency\":\"EUR\",\"balance\":12.50,\"status\":\"ACTIVE\",\"accountNumber\":\"SK123\"}");
                FinCareApp.accounts = List.of(FinCareApp.account);
                var transfer = json.createObjectNode().put("senderAccountId", 1)
                        .put("sourceAmount", new java.math.BigDecimal("5E+2"));
                assertEquals("500.00 EUR", com.fincarefrontend.transfers.History.amount(transfer));
                transfer.put("sourceAmount", new java.math.BigDecimal("0.015"));
                assertEquals("0.015 EUR", com.fincarefrontend.transfers.History.amount(transfer));

                FinCareApp.stage = new javafx.stage.Stage();
                FinCareApp.stage.setScene(new javafx.scene.Scene(FinCareApp.loader("Workspace").load(), 1120, 710));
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
                        "Admin", "NewAccount", "SendMoney", "SaveRecipient", "TransferDetails")) {
                    Parent root = FinCareApp.loader(view).load();
                    assertNotNull(root, view);
                }
                assertEquals("10M", com.fincarefrontend.accounts.Money.compact(new java.math.BigDecimal("10000000")));
                assertEquals("100M", com.fincarefrontend.accounts.Money.compact(new java.math.BigDecimal("100000000")));
                Language.toggle();
                for (String view : List.of("Login", "Register", "Workspace", "Home", "Admin", "Settings", "SendMoney", "Receive", "History", "TransferDetails", "SaveRecipient", "NewAccount"))
                    assertNotNull(FinCareApp.loader(view).load());
                Language.toggle();
                for (int language = 0; language < 2; language++) {
                    for (int width : new int[]{400, 800, 1140, 1440}) {
                        Parent root = FinCareApp.loader("Workspace").load();
                        new javafx.scene.Scene(root, width, 700);
                        FinCareApp.workspace.page("Home");
                        root.applyCss();
                        root.layout();
                        var dashboard = (javafx.scene.layout.TilePane) root.lookup("#mainPage");
                        assertNotNull(dashboard);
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
            finished.get(20, TimeUnit.SECONDS);
        } finally {
            Platform.exit();
        }
    }
}
