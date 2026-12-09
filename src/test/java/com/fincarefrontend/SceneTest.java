package com.fincarefrontend;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import javafx.scene.Parent;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SceneTest {
    @Test void loadsEverySceneWithItsController() throws Exception {
        var finished = new CompletableFuture<Void>();
        Platform.startup(() -> {
            try {
                var json = new ObjectMapper();
                FinCareApp.user = json.readTree("{\"firstName\":\"Test\",\"lastName\":\"User\",\"role\":\"CUSTOMER\"}");
                FinCareApp.account = json.readTree("{\"id\":1,\"currency\":\"EUR\",\"balance\":12.50,\"status\":\"ACTIVE\",\"accountNumber\":\"SK123\"}");
                FinCareApp.accounts = List.of(FinCareApp.account);
                for (String view : List.of("Login", "Register", "Workspace", "Home", "Receive", "History", "Settings",
                        "Admin", "NewAccount", "SendMoney", "SaveRecipient", "TransferDetails")) {
                    Parent root = FinCareApp.loader(view).load();
                    assertNotNull(root, view);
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
