package com.club;

import java.net.URL;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        try {
            // Load Login UI
            URL fxmlPath = getClass().getResource("/fxml/Login.fxml");
            if (fxmlPath == null) {
                throw new RuntimeException("Cannot find /fxml/Login.fxml in resources");
            }

            FXMLLoader loader = new FXMLLoader(fxmlPath);
            Parent root = loader.load();

            Scene scene = new Scene(root);

            // Load CSS safely
            URL cssPath = getClass().getResource("/css/style.css");
            if (cssPath != null) {
                scene.getStylesheets().add(cssPath.toExternalForm());
            } else {
                System.err.println("Warning: Could not find /css/style.css");
            }

            // Configure Stage
            stage.setTitle("Football Club Membership System");
            stage.setScene(scene);

            stage.setResizable(true);
            stage.setMaximized(false);   

            stage.show();

        } catch (Exception e) {
            System.err.println("Application startup error:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
