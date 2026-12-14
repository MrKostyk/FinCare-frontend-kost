package com.fincarefrontend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fincarefrontend.api.BankApi;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.*;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class FinCareApp extends Application {
    public static final BankApi api = Factory.INSTANCE.getApi();
    public static Stage stage;
    public static WorkspaceController workspace;
    public static JsonNode user;
    public static JsonNode account;
    public static List<JsonNode> accounts = List.of();
    public static List<JsonNode> recipients = List.of();
    public static List<JsonNode> transfers = List.of();

    @Override
    public void start(Stage primary) {
        stage = primary;
        stage.setTitle("FinCare");
        screen("Login", 440, 455);
        stage.show();
    }

    public static FXMLLoader loader(String name) {
        return new FXMLLoader(FinCareApp.class.getResource(name + ".fxml"), Language.bundle());
    }

    public static <T> T screen(String name, int width, int height) {
        try {
            FXMLLoader loader = loader(name);
            Parent root = loader.load();
            stage.setMinWidth(400);
            stage.setMinHeight(name.equals("Register") ? 510 : 420);
            stage.setScene(new Scene(root, width, height));
            stage.sizeToScene();
            stage.centerOnScreen();
            return loader.getController();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot open " + name, e);
        }
    }

    public static void dialog(String name, Consumer<Object> configure) {
        try {
            var loader = loader(name);
            Parent root = loader.load();
            configure.accept(loader.getController());
            Stage popup = new Stage();
            popup.initOwner(stage);
            popup.initModality(Modality.WINDOW_MODAL);
            popup.setTitle("FinCare");
            popup.setScene(new Scene(root));
            popup.showAndWait();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot open " + name, e);
        }
    }

    public static <T> void run(javafx.scene.Node anchor, Callable<T> work, Consumer<T> success) {
        Parent root = anchor.getScene().getRoot();
        root.setDisable(true);
        var window = (Stage) root.getScene().getWindow();
        javafx.event.EventHandler<WindowEvent> guard = WindowEvent::consume;
        window.addEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, guard);
        Thread.startVirtualThread(() -> {
            try {
                T result = work.call();
                Platform.runLater(() -> {
                    root.setDisable(false);
                    window.removeEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, guard);
                    try {
                        success.accept(result);
                    } catch (Throwable error) {
                        showError(window, error);
                    }
                });
            } catch (Throwable error) {
                Platform.runLater(() -> {
                    root.setDisable(false);
                    window.removeEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, guard);
                    showError(window, error);
                });
            }
        });
    }

    private static void showError(Window window, Throwable error) {
        String message = "Request failed. Check the connection or account status.";
        if (error instanceof java.net.ConnectException) message = "Cannot connect to the server.";
        if (error instanceof BankApi.Failure failure && failure.status == 401) {
            message = "Check your email and password or account approval.";
        }
        var alert = new Alert(Alert.AlertType.ERROR, Language.text(message));
        alert.setHeaderText(null);
        alert.setTitle("FinCare");
        alert.initOwner(window);
        alert.showAndWait();
    }

    public static boolean adminRole() {
        return user != null && user.path("role").asText().equals("ADMIN");
    }

    public static String fullName() {
        return user.path("firstName").asText() + " " + user.path("lastName").asText();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
