package com.localservicefinder.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.regex.Pattern;

public class SignUpController {

    @FXML private VBox signupContainer;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextArea addressField;
    @FXML private ComboBox<String> userTypeCombo;
    @FXML private CheckBox termsCheckbox;

    @FXML
    private void initialize() {
        System.out.println("SignUpController initialized");

        // Initialize user type combo box
        userTypeCombo.getItems().addAll("Service Consumer", "Service Provider");
        userTypeCombo.setValue("Service Consumer");

        // Set focus to first name field
        if (firstNameField != null) {
            firstNameField.requestFocus();
        }
    }

    @FXML
    private void handleSignUp() {
        if (validateForm()) {
            // Simulate user registration
            String userType = userTypeCombo.getValue();
            String fullName = firstNameField.getText().trim() + " " + lastNameField.getText().trim();

            showAlert("Success", "Account created successfully for " + fullName + " as " + userType + "!");

            // Navigate back to login
            handleBackToLogin();
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            Stage stage = (Stage) signupContainer.getScene().getWindow();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 600, 700);

            String css = getClass().getResource("/css/app.css") != null ?
                    getClass().getResource("/css/app.css").toExternalForm() : null;
            if (css != null) {
                scene.getStylesheets().add(css);
            }

            stage.setScene(scene);
            stage.setTitle("Local Service Finder - Login");
            stage.setResizable(true);
            System.out.println("Navigated back to login");

        } catch (IOException e) {
            System.err.println("Failed to load login screen: " + e.getMessage());
            showAlert("Error", "Failed to navigate to login screen.");
        }
    }

    private boolean validateForm() {
        // Check required fields
        if (isFieldEmpty(firstNameField, "First Name") ||
                isFieldEmpty(lastNameField, "Last Name") ||
                isFieldEmpty(emailField, "Email") ||
                isFieldEmpty(phoneField, "Phone") ||
                isFieldEmpty(usernameField, "Username") ||
                isFieldEmpty(passwordField, "Password") ||
                isFieldEmpty(confirmPasswordField, "Confirm Password")) {
            return false;
        }

        // Validate email format
        if (!isValidEmail(emailField.getText().trim())) {
            showAlert("Invalid Email", "Please enter a valid email address.");
            emailField.requestFocus();
            return false;
        }

        // Validate phone format
        if (!isValidPhone(phoneField.getText().trim())) {
            showAlert("Invalid Phone", "Please enter a valid phone number (10-15 digits).");
            phoneField.requestFocus();
            return false;
        }

        // Validate username
        String username = usernameField.getText().trim();
        if (username.length() < 3) {
            showAlert("Invalid Username", "Username must be at least 3 characters long.");
            usernameField.requestFocus();
            return false;
        }

        // Validate password strength
        String password = passwordField.getText();
        if (password.length() < 6) {
            showAlert("Weak Password", "Password must be at least 6 characters long.");
            passwordField.requestFocus();
            return false;
        }

        // Check password confirmation
        if (!password.equals(confirmPasswordField.getText())) {
            showAlert("Password Mismatch", "Passwords do not match.");
            confirmPasswordField.requestFocus();
            return false;
        }

        // Check terms and conditions
        if (!termsCheckbox.isSelected()) {
            showAlert("Terms Required", "Please accept the Terms and Conditions to continue.");
            return false;
        }

        return true;
    }

    private boolean isFieldEmpty(TextField field, String fieldName) {
        if (field.getText().trim().isEmpty()) {
            showAlert("Required Field", fieldName + " is required.");
            field.requestFocus();
            return true;
        }
        return false;
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }

    private boolean isValidPhone(String phone) {
        // Remove all non-digits
        String digits = phone.replaceAll("\\D", "");
        return digits.length() >= 10 && digits.length() <= 15;
    }

    @FXML
    private void handleShowTerms() {
        showAlert("Terms and Conditions",
                "Terms and Conditions:\n\n" +
                        "1. You agree to provide accurate information.\n" +
                        "2. You are responsible for maintaining account security.\n" +
                        "3. Service providers must be licensed and insured.\n" +
                        "4. All transactions are subject to our privacy policy.\n" +
                        "5. We reserve the right to suspend accounts for violations.\n\n" +
                        "By using this service, you agree to these terms.");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}