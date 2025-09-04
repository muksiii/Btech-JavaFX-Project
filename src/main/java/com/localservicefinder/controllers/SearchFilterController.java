package com.localservicefinder.controllers;

import com.jfoenix.controls.JFXComboBox;
import com.jfoenix.controls.JFXSlider;
import com.localservicefinder.models.ServiceInfo;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.controlsfx.control.Rating;

import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

public class SearchFilterController implements Initializable {

    @FXML private TextField searchField;
    @FXML private JFXComboBox<String> categoryFilter;
    @FXML private JFXComboBox<String> locationFilter;
    @FXML private JFXComboBox<String> priceRangeFilter;
    @FXML private JFXComboBox<String> ratingFilter;
    @FXML private JFXSlider priceSlider;
    @FXML private Label priceRangeLabel;
    @FXML private Label resultsCountLabel;
    @FXML private VBox searchResultsContainer;
    @FXML private CheckBox instantBookingCheck;
    @FXML private CheckBox verifiedProviderCheck;
    @FXML private CheckBox emergencyServiceCheck;

    private final ObservableList<ServiceInfo> allServices = FXCollections.observableArrayList();
    private final ObservableList<ServiceInfo> filteredServices = FXCollections.observableArrayList();
    private final Map<String, String> priceRanges = new LinkedHashMap<>();
    private final Map<String, String> ratingRanges = new LinkedHashMap<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupFilters();
        setupEventHandlers();
        loadSampleData();
        performSearch();
    }

    private void setupFilters() {
        // Category filter
        categoryFilter.getItems().addAll(
            "All Categories",
            "Home Cleaning",
            "Plumbing",
            "Electrical",
            "Handyman",
            "Gardening",
            "Painting",
            "Moving & Storage",
            "Personal Training",
            "Tutoring"
        );
        categoryFilter.setValue("All Categories");

        // Location filter
        locationFilter.getItems().addAll(
            "All Locations",
            "New York, NY",
            "Los Angeles, CA",
            "Chicago, IL",
            "Houston, TX",
            "Phoenix, AZ",
            "Philadelphia, PA"
        );
        locationFilter.setValue("All Locations");

        // Price range filter
        priceRanges.put("Any Price", "0-10000");
        priceRanges.put("Under $50", "0-50");
        priceRanges.put("$50 - $100", "50-100");
        priceRanges.put("$100 - $200", "100-200");
        priceRanges.put("$200 - $500", "200-500");
        priceRanges.put("Over $500", "500-10000");
        
        priceRangeFilter.getItems().addAll(priceRanges.keySet());
        priceRangeFilter.setValue("Any Price");

        // Rating filter
        ratingRanges.put("Any Rating", "0-5");
        ratingRanges.put("3.0+ Stars", "3-5");
        ratingRanges.put("4.0+ Stars", "4-5");
        ratingRanges.put("4.5+ Stars", "4.5-5");
        
        ratingFilter.getItems().addAll(ratingRanges.keySet());
        ratingFilter.setValue("Any Rating");

        // Price slider
        priceSlider.setMin(0);
        priceSlider.setMax(1000);
        priceSlider.setValue(500);
        priceSlider.setBlockIncrement(50);
        priceSlider.setMajorTickUnit(100);
        priceSlider.setShowTickMarks(true);
        priceSlider.setShowTickLabels(true);
        updatePriceLabel(500);
    }

    private void setupEventHandlers() {
        // Update price label when slider changes
        priceSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            updatePriceLabel(newVal.doubleValue());
        });
    }

    private void updatePriceLabel(double value) {
        priceRangeLabel.setText(String.format("$%.0f", value));
    }

    @FXML
    private void handleSearch() {
        performSearch();
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        categoryFilter.setValue("All Categories");
        locationFilter.setValue("All Locations");
        priceRangeFilter.setValue("Any Price");
        ratingFilter.setValue("Any Rating");
        priceSlider.setValue(500);
        instantBookingCheck.setSelected(false);
        verifiedProviderCheck.setSelected(false);
        emergencyServiceCheck.setSelected(false);
        performSearch();
    }

    @FXML
    private void handleSaveSearch() {
        // TODO: Implement save search functionality
        showAlert("Search Saved", "Your search criteria has been saved.", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleAdvancedSearch() {
        // Toggle advanced filters visibility
        // This would be implemented if you have collapsible advanced filters
    }

    private void performSearch() {
        String searchText = searchField.getText().toLowerCase().trim();
        String category = categoryFilter.getValue();
        String location = locationFilter.getValue();
        double maxPrice = priceSlider.getValue();
        String rating = ratingFilter.getValue();
        boolean instantOnly = instantBookingCheck.isSelected();
        boolean verifiedOnly = verifiedProviderCheck.isSelected();
        boolean emergencyOnly = emergencyServiceCheck.isSelected();

        List<ServiceInfo> filtered = allServices.stream()
            .filter(service -> {
                // Search text filter
                if (!searchText.isEmpty() &&
                    !service.getName().toLowerCase().contains(searchText) &&
                    !service.getDescription().toLowerCase().contains(searchText) &&
                    !service.getCategory().toLowerCase().contains(searchText)) {
                    return false;
                }

                // Category filter
                if (!category.equals("All Categories") && !service.getCategory().equals(category)) {
                    return false;
                }

                // Location filter
                if (!location.equals("All Locations") && !service.getLocation().equals(location)) {
                    return false;
                }

                // Price filter
                if (service.getPrice() > maxPrice) {
                    return false;
                }

                // Rating filter
                if (!rating.equals("Any Rating") && 
                    ((rating.equals("4.5+ Stars") && service.getRating() < 4.5) ||
                     (rating.equals("4.0+ Stars") && service.getRating() < 4.0) ||
                     (rating.equals("3.0+ Stars") && service.getRating() < 3.0))) {
                    return false;
                }

                // Feature filters
                if (instantOnly && !service.isInstantBooking()) {
                    return false;
                }
                if (verifiedOnly && !service.isVerifiedProvider()) {
                    return false;
                }
                if (emergencyOnly && !service.isEmergencyService()) {
                    return false;
                }

                return true;
            })
            .sorted((s1, s2) -> Double.compare(s2.getRating(), s1.getRating())) // Sort by rating by default
            .collect(Collectors.toList());

        filteredServices.clear();
        filteredServices.addAll(filtered);
        displaySearchResults(filtered);
    }

    private void displaySearchResults(List<ServiceInfo> results) {
        searchResultsContainer.getChildren().clear();
        
        if (results.isEmpty()) {
            Label noResults = new Label("No services found matching your criteria.");
            noResults.getStyleClass().add("no-results");
            noResults.setStyle("-fx-text-fill: -text-secondary; -fx-font-style: italic; -fx-padding: 40 0;");
            searchResultsContainer.getChildren().add(noResults);
            resultsCountLabel.setText("0 services found");
            return;
        }

        resultsCountLabel.setText(String.format("%d %s found", 
            results.size(), 
            results.size() == 1 ? "service" : "services"));

        for (ServiceInfo service : results) {
            VBox serviceCard = createServiceCard(service);
            searchResultsContainer.getChildren().add(serviceCard);
            
            // Add fade-in animation
            FadeTransition ft = new FadeTransition(Duration.millis(300), serviceCard);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();
        }
    }

    private VBox createServiceCard(ServiceInfo service) {
        VBox card = new VBox();
        card.getStyleClass().add("service-card");
        card.setSpacing(12);
        card.setStyle("-fx-padding: 16; -fx-background-radius: 12;");
        
        // Service header with title and category
        HBox header = new HBox();
        header.setSpacing(8);
        header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        
        Label titleLabel = new Label(service.getName());
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: 600; -fx-text-fill: -text-primary;");
        
        Label categoryLabel = new Label(service.getCategory());
        categoryLabel.setStyle(
            "-fx-background-color: rgba(99, 102, 241, 0.1); " +
            "-fx-text-fill: -primary; -fx-padding: 2 8; -fx-background-radius: 4;"
        );
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label priceLabel = new Label(String.format("$%.2f", service.getPrice()));
        priceLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: 700; -fx-text-fill: -text-primary;");
        
        header.getChildren().addAll(titleLabel, categoryLabel, spacer, priceLabel);
        
        // Service description
        Label descriptionLabel = new Label(service.getDescription());
        descriptionLabel.setWrapText(true);
        descriptionLabel.setStyle("-fx-text-fill: -text-secondary; -fx-font-size: 14px;");
        
        // Service footer with rating and features
        HBox footer = new HBox();
        footer.setSpacing(16);
        footer.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        
        // Rating
        HBox ratingBox = new HBox(4);
        ratingBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        
        Rating rating = new Rating();
        rating.setRating(service.getRating());
        rating.setDisable(true);
        rating.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        Label ratingLabel = new Label(String.format("%.1f (%d)", service.getRating(), service.getReviewCount()));
        ratingLabel.setStyle("-fx-text-fill: -text-secondary; -fx-font-size: 13px;");
        
        ratingBox.getChildren().addAll(rating, ratingLabel);
        
        // Features
        HBox featuresBox = new HBox(12);
        featuresBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        
        if (service.isInstantBooking()) {
            featuresBox.getChildren().add(createFeatureBadge("BOLT", "Instant Booking"));
        }
        if (service.isVerifiedProvider()) {
            featuresBox.getChildren().add(createFeatureBadge("CHECK_CIRCLE", "Verified"));
        }
        if (service.isEmergencyService()) {
            featuresBox.getChildren().add(createFeatureBadge("AMBULANCE", "Emergency"));
        }
        
        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);
        
        // View Details button
        Button viewButton = new Button("View Details");
        viewButton.getStyleClass().add("secondary-button");
        viewButton.setStyle("-fx-padding: 6 12; -fx-font-size: 13px;");
        viewButton.setOnAction(e -> viewServiceDetails(service));
        
        footer.getChildren().addAll(ratingBox, featuresBox, footerSpacer, viewButton);
        
        // Add all elements to card
        card.getChildren().addAll(header, descriptionLabel, footer);
        
        // Add hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-padding: 16; " +
                "-fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 15, 0, 0, 4);"
            );
        });
        
        card.setOnMouseExited(e -> {
            card.setStyle(
                "-fx-padding: 16; " +
                "-fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 2);"
            );
        });
        
        // Make entire card clickable
        card.setOnMouseClicked(e -> viewServiceDetails(service));
        
        return card;
    }
    
    private HBox createFeatureBadge(String icon, String text) {
        HBox badge = new HBox(4);
        badge.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-text-fill: -primary; -fx-font-size: 12px;");
        
        Label textLabel = new Label(text);
        textLabel.setStyle("-fx-text-fill: -text-secondary; -fx-font-size: 12px;");
        
        badge.getChildren().addAll(iconLabel, textLabel);
        return badge;
    }
    
    private void viewServiceDetails(ServiceInfo service) {
        // TODO: Implement service details view navigation
        showAlert("Service Details", 
            String.format("Viewing details for: %s\n\nCategory: %s\nPrice: $%.2f\nRating: %.1f/5.0 (%d reviews)",
                service.getName(),
                service.getCategory(),
                service.getPrice(),
                service.getRating(),
                service.getReviewCount()),
            Alert.AlertType.INFORMATION);
    }
    
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private void loadSampleData() {
        // This would be replaced with actual data loading from a service/database
        allServices.addAll(Arrays.asList(
            new ServiceInfo("Deep Cleaning Service", "Professional deep cleaning for your entire home.", 
                "Home Cleaning", "New York, NY", 199.99, 4.8, 124, true, true, false),
                
            new ServiceInfo("Emergency Plumber", "24/7 emergency plumbing services available.", 
                "Plumbing", "Los Angeles, CA", 149.99, 4.9, 87, true, true, true),
                
            new ServiceInfo("Electrical Repairs", "Certified electricians for all your electrical needs.", 
                "Electrical", "Chicago, IL", 129.99, 4.7, 56, true, true, true),
                
            new ServiceInfo("Gardening & Landscaping", "Transform your outdoor space with our expert gardeners.", 
                "Gardening", "Houston, TX", 89.99, 4.6, 42, false, true, false),
                
            new ServiceInfo("House Painting", "Interior and exterior painting services.", 
                "Painting", "Phoenix, AZ", 349.99, 4.5, 93, false, true, false),
                
            new ServiceInfo("Moving Services", "Professional movers for a stress-free relocation.", 
                "Moving & Storage", "New York, NY", 499.99, 4.4, 67, true, true, false),
                
            new ServiceInfo("Personal Trainer", "Custom fitness programs to help you reach your goals.", 
                "Personal Training", "Los Angeles, CA", 69.99, 4.9, 112, true, true, false),
                
            new ServiceInfo("Math Tutoring", "Expert math tutoring for all grade levels.", 
                "Tutoring", "Chicago, IL", 49.99, 4.8, 78, true, true, false)
        ));
    }
}