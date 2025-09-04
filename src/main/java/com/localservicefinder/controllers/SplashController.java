package com.localservicefinder.controllers;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class SplashController {

    @FXML
    private VBox rootNode; // Reference to the root VBox in splash.fxml

    @FXML
    private void initialize() {
        System.out.println("SplashController initialized");
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(3), event -> {
            try {
                loadLoginScreen();
            } catch (IOException e) {
                System.err.println("Failed to load Login Screen: " + e.getMessage());
                e.printStackTrace();
            }
        }));
        timeline.setCycleCount(1);
        timeline.play();
    }

    private void loadLoginScreen() throws IOException {
        System.out.println("Attempting to load login.fxml...");

        if (rootNode == null) {
            System.err.println("Error: rootNode is null");
            return;
        }

        Stage stage = (Stage) rootNode.getScene().getWindow();
        if (stage == null) {
            System.err.println("Error: Stage is null");
            return;
        }

        System.out.println("Stage retrieved: " + stage);

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        if (fxmlLoader.getLocation() == null) {
            System.err.println("Error: login.fxml not found at /fxml/login.fxml");
            return;
        }

        System.out.println("FXMLLoader created. Loading FXML...");
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        System.out.println("Scene loaded. Adding stylesheet...");
        String css = getClass().getResource("/css/app.css") != null ?
                getClass().getResource("/css/app.css").toExternalForm() : null;

        if (css == null) {
            System.err.println("Warning: app.css not found at /css/app.css");
        } else {
            scene.getStylesheets().add(css);
            System.out.println("Stylesheet added.");
        }

        stage.setScene(scene);
        System.out.println("Login Screen displayed.");
    }
}