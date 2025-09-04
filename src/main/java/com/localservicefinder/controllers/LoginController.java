package com.localservicefinder.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private VBox loginContainer;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private void initialize() {
        System.out.println("LoginController initialized");

        // Set focus to username field
        if (usernameField != null) {
            usernameField.requestFocus();
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Basic validation
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please enter both username and password.");
            return;
        }

        // Simple authentication (in real app, this would be database-based)
        if (isValidUser(username, password)) {
            System.out.println("Login successful for user: " + username);
            loadDashboard();
        } else {
            showAlert("Login Failed", "Invalid username or password.");
            passwordField.clear();
        }
    }

    @FXML
    private void handleSignUp() {
        try {
            loadSignUpScreen();
        } catch (IOException e) {
            System.err.println("Failed to load Sign Up screen: " + e.getMessage());
            showAlert("Error", "Failed to load Sign Up screen.");
        }
    }

    @FXML
    private void handleForgotPassword() {
        showAlert("Forgot Password", "Password recovery feature will be implemented soon!");
    }

    @FXML
    private void handleGuestLogin() {
        System.out.println("Guest login initiated");
        loadDashboard();
    }

    private boolean isValidUser(String username, String password) {
        // Demo credentials - in real app, check against database
        return (username.equals("admin") && password.equals("admin123")) ||
                (username.equals("user") && password.equals("user123")) ||
                (username.equals("demo") && password.equals("demo123"));
    }

    private void loadDashboard() {
        try {
            System.out.println("Loading dashboard...");
            Stage stage = (Stage) loginContainer.getScene().getWindow();

            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1200, 800);

            String css = getClass().getResource("/css/app.css") != null ?
                    getClass().getResource("/css/app.css").toExternalForm() : null;
            if (css != null) {
                scene.getStylesheets().add(css);
            }

            stage.setScene(scene);
            stage.setTitle("Local Service Finder - Dashboard");
            stage.setResizable(true);
            stage.setMaximized(true);
            stage.centerOnScreen();
            System.out.println("Dashboard loaded successfully.");

        } catch (IOException e) {
            System.err.println("Failed to load dashboard: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load dashboard.");
        }
    }

    private void loadSignUpScreen() throws IOException {
        System.out.println("Loading sign up screen...");
        Stage stage = (Stage) loginContainer.getScene().getWindow();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/signup.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 700);

        String css = getClass().getResource("/css/app.css") != null ?
                getClass().getResource("/css/app.css").toExternalForm() : null;
        if (css != null) {
            scene.getStylesheets().add(css);
        }

        stage.setScene(scene);
        stage.setTitle("Local Service Finder - Sign Up");
        stage.setResizable(true);
        System.out.println("Sign up screen loaded.");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}