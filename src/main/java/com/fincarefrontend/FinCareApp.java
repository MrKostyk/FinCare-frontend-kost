package com.fincarefrontend;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class FinCareApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("AppEntry.fxml"));
        loader.setController(new BankController(BankServiceFactory.INSTANCE.getBankService()));
        Scene scene = new Scene(loader.load(), 1280, 900);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setTitle("FinCare");
        stage.setMinWidth(1150);
        stage.setMinHeight(760);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
