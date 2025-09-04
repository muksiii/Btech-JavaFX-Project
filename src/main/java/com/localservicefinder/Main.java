package com.localservicefinder;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        System.out.println("Starting application...");

        // Load splash screen FXML
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/fxml/splash.fxml"));

        if (fxmlLoader.getLocation() == null) {
            System.err.println("Error: splash.fxml not found at /fxml/splash.fxml");
            return;
        }

        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        // Add CSS stylesheet
        String css = Main.class.getResource("/css/app.css") != null ?
                Main.class.getResource("/css/app.css").toExternalForm() : null;

        if (css == null) {
            System.err.println("Warning: app.css not found at /css/app.css");
        } else {
            scene.getStylesheets().add(css);
            System.out.println("Stylesheet loaded successfully.");
        }

        stage.setTitle("Local Service Finder");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMaximized(false);
        stage.show();

        System.out.println("Splash screen displayed.");
    }

    public static void main(String[] args) {
        launch();
    }
}