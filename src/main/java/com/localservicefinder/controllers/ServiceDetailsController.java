package com.localservicefinder.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ServiceDetailsController {

    @FXML private VBox serviceDetailsContainer;
    @FXML private Label serviceNameLabel;
    @FXML private Label servicePriceLabel;
    @FXML private Label serviceRatingLabel;
    @FXML private Label serviceDescriptionLabel;
    @FXML private Label providerNameLabel;
    @FXML private Label providerLocationLabel;
    @FXML private VBox reviewsContainer;
    @FXML private VBox galleryContainer;
    @FXML private Button bookNowButton;
    @FXML private Button contactProviderButton;
    @FXML private ComboBox<String> servicePackageCombo;
    @FXML private TextArea specialRequestsArea;

    private ServiceInfo currentService;
    private ProviderInfo currentProvider;

    public void initializeWithService(ServiceInfo service, ProviderInfo provider) {
        this.currentService = service;
        this.currentProvider = provider;
        loadServiceDetails();
    }

    @FXML
    private void initialize() {
        System.out.println("ServiceDetailsController initialized");

        // Initialize service packages
        servicePackageCombo.getItems().addAll(
                "Basic Service - $" + (currentService != null ? currentService.getPrice() : 50),
                "Standard Service - $" + (currentService != null ? (currentService.getPrice() + 25) : 75),
                "Premium Service - $" + (currentService != null ? (currentService.getPrice() + 50) : 100)
        );
        servicePackageCombo.setValue(servicePackageCombo.getItems().get(0));
    }

    private void loadServiceDetails() {
        if (currentService != null) {
            serviceNameLabel.setText(currentService.getName());
            servicePriceLabel.setText("Starting from $" + currentService.getPrice());
            serviceRatingLabel.setText("★".repeat(5) + " " + currentService.getRating() + " (128 reviews)");
            serviceDescriptionLabel.setText(getDetailedDescription(currentService.getName()));
        }

        if (currentProvider != null) {
            providerNameLabel.setText(currentProvider.getName());
            providerLocationLabel.setText("📍 Downtown Area, 2.3 miles away");
        }

        loadReviews();
        loadServiceGallery();
    }

    private String getDetailedDescription(String serviceName) {
        switch (serviceName.toLowerCase()) {
            case "house cleaning":
                return "Professional house cleaning service including dusting, vacuuming, mopping, " +
                        "bathroom and kitchen cleaning. We use eco-friendly products and provide " +
                        "all necessary equipment. Available for one-time or recurring appointments.";
            case "plumbing repair":
                return "Expert plumbing services for all your home needs. From leaky faucets to " +
                        "major pipe repairs, our licensed plumbers handle it all. 24/7 emergency " +
                        "service available with upfront pricing.";
            case "electrical work":
                return "Licensed electrical services for residential and commercial properties. " +
                        "Installations, repairs, upgrades, and safety inspections. All work " +
                        "guaranteed and code compliant.";
            default:
                return "Professional service provided by experienced and trusted providers. " +
                        "Quality work guaranteed with competitive pricing.";
        }
    }

    private void loadReviews() {
        reviewsContainer.getChildren().clear();

        List<Review> reviews = getSampleReviews();
        for (Review review : reviews) {
            VBox reviewCard = createReviewCard(review);
            reviewsContainer.getChildren().add(reviewCard);
        }
    }

    private VBox createReviewCard(Review review) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-padding: 15;");

        HBox header = new HBox(10);
        header.setStyle("-fx-alignment: center-left;");

        Label nameLabel = new Label(review.getCustomerName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label ratingLabel = new Label("★".repeat(review.getRating()));
        ratingLabel.setStyle("-fx-text-fill: #ffd700; -fx-font-size: 14px;");

        Label dateLabel = new Label(review.getDate());
        dateLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(nameLabel, ratingLabel, spacer, dateLabel);

        Label commentLabel = new Label(review.getComment());
        commentLabel.setWrapText(true);
        commentLabel.setStyle("-fx-text-fill: #444; -fx-font-size: 13px;");

        card.getChildren().addAll(header, commentLabel);
        return card;
    }

    private void loadServiceGallery() {
        galleryContainer.getChildren().clear();

        // Simulate service images
        HBox imageRow = new HBox(10);
        for (int i = 1; i <= 4; i++) {
            VBox imageCard = new VBox(5);
            imageCard.setPrefSize(120, 90);
            imageCard.setStyle("-fx-background-color: #e9ecef; -fx-background-radius: 8; " +
                    "-fx-alignment: center; -fx-cursor: hand;");

            Label imageLabel = new Label("📷");
            imageLabel.setStyle("-fx-font-size: 24px;");

            Label captionLabel = new Label("Photo " + i);
            captionLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666;");

            imageCard.getChildren().addAll(imageLabel, captionLabel);
            imageRow.getChildren().add(imageCard);
        }

        galleryContainer.getChildren().add(imageRow);
    }

    @FXML
    private void handleBookNow() {
        try {
            showBookingDialog();
        } catch (Exception e) {
            showAlert("Error", "Failed to open booking dialog: " + e.getMessage());
        }
    }

    @FXML
    private void handleContactProvider() {
        showContactDialog();
    }

    @FXML
    private void handleBackToDashboard() {
        try {
            Stage stage = (Stage) serviceDetailsContainer.getScene().getWindow();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1200, 800);

            String css = getClass().getResource("/css/app.css") != null ?
                    getClass().getResource("/css/app.css").toExternalForm() : null;
            if (css != null) {
                scene.getStylesheets().add(css);
            }

            stage.setScene(scene);
            System.out.println("Navigated back to dashboard");

        } catch (IOException e) {
            System.err.println("Failed to load dashboard: " + e.getMessage());
            showAlert("Error", "Failed to return to dashboard.");
        }
    }

    private void showBookingDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Book Service");
        dialog.setHeaderText("Book " + (currentService != null ? currentService.getName() : "Service"));

        // Create dialog content
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        // Date selection
        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
        grid.add(new Label("Preferred Date:"), 0, 0);
        grid.add(datePicker, 1, 0);

        // Time selection
        ComboBox<String> timeCombo = new ComboBox<>();
        timeCombo.getItems().addAll(
                "9:00 AM", "10:00 AM", "11:00 AM", "12:00 PM",
                "1:00 PM", "2:00 PM", "3:00 PM", "4:00 PM", "5:00 PM"
        );
        timeCombo.setValue("10:00 AM");
        grid.add(new Label("Preferred Time:"), 0, 1);
        grid.add(timeCombo, 1, 1);

        // Service package
        ComboBox<String> packageCombo = new ComboBox<>();
        packageCombo.getItems().addAll(servicePackageCombo.getItems());
        packageCombo.setValue(servicePackageCombo.getValue());
        grid.add(new Label("Service Package:"), 0, 2);
        grid.add(packageCombo, 1, 2);

        // Special requests
        TextArea requestsArea = new TextArea();
        requestsArea.setPromptText("Any special requests or instructions...");
        requestsArea.setPrefRowCount(3);
        grid.add(new Label("Special Requests:"), 0, 3);
        grid.add(requestsArea, 1, 3);

        // Contact info
        TextField phoneField = new TextField();
        phoneField.setPromptText("Your phone number");
        grid.add(new Label("Phone Number:"), 0, 4);
        grid.add(phoneField, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Show dialog
        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String bookingDetails = String.format(
                        "Booking confirmed!\n\nService: %s\nProvider: %s\nDate: %s\nTime: %s\nPackage: %s\nPhone: %s",
                        currentService != null ? currentService.getName() : "Service",
                        currentProvider != null ? currentProvider.getName() : "Provider",
                        datePicker.getValue(),
                        timeCombo.getValue(),
                        packageCombo.getValue(),
                        phoneField.getText()
                );
                showAlert("Booking Confirmed", bookingDetails);
            }
        });
    }

    private void showContactDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Contact Provider");
        alert.setHeaderText(currentProvider != null ? "Contact " + currentProvider.getName() : "Contact Provider");
        alert.setContentText(
                "Phone: (555) 123-4567\n" +
                        "Email: contact@provider.com\n" +
                        "Address: 123 Service Street\n" +
                        "Business Hours: Mon-Fri 8AM-6PM\n\n" +
                        "Response time: Usually within 2 hours"
        );
        alert.showAndWait();
    }

    private List<Review> getSampleReviews() {
        List<Review> reviews = new ArrayList<>();
        reviews.add(new Review("Sarah Johnson", 5, "Excellent service! Very professional and thorough.", "2025-08-10"));
        reviews.add(new Review("Mike Chen", 4, "Good work, arrived on time. Would recommend.", "2025-08-08"));
        reviews.add(new Review("Emma Davis", 5, "Outstanding quality! Will definitely book again.", "2025-08-05"));
        reviews.add(new Review("John Smith", 4, "Professional and efficient. Fair pricing.", "2025-08-02"));
        return reviews;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Inner classes for data models
    public static class ServiceInfo {
        private String name, description;
        private double rating;
        private int price;

        public ServiceInfo(String name, String description, double rating, int price) {
            this.name = name;
            this.description = description;
            this.rating = rating;
            this.price = price;
        }

        // Getters
        public String getName() { return name; }
        public String getDescription() { return description; }
        public double getRating() { return rating; }
        public int getPrice() { return price; }
    }

    public static class ProviderInfo {
        private String name, category, status;
        private double rating;
        private int reviews;

        public ProviderInfo(String name, String category, double rating, int reviews, String status) {
            this.name = name;
            this.category = category;
            this.rating = rating;
            this.reviews = reviews;
            this.status = status;
        }

        // Getters
        public String getName() { return name; }
        public String getCategory() { return category; }
        public double getRating() { return rating; }
        public int getReviews() { return reviews; }
        public String getStatus() { return status; }
    }

    public static class Review {
        private String customerName, comment, date;
        private int rating;

        public Review(String customerName, int rating, String comment, String date) {
            this.customerName = customerName;
            this.rating = rating;
            this.comment = comment;
            this.date = date;
        }

        // Getters
        public String getCustomerName() { return customerName; }
        public int getRating() { return rating; }
        public String getComment() { return comment; }
        public String getDate() { return date; }
    }
}