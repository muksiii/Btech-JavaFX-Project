package com.localservicefinder.controllers;

import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Callback;
import java.util.stream.Collectors;


public class DashboardController {

    @FXML private BorderPane dashboardContainer;
    @FXML private VBox sidebar;
    @FXML private VBox contentArea;
    @FXML private Label welcomeLabel;
    @FXML private Label pageTitle;
    @FXML private VBox mainContent;

    // Navigation buttons
    @FXML private Button navHome;
    @FXML private Button navServices;
    @FXML private Button navProviders;
    @FXML private Button navBookings;
    @FXML private Button navProfile;
    @FXML private Button navLogout;

    private String currentUser = "Guest";
    private Button activeNavButton;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    private ProgressIndicator loadingIndicator;
    private List<ServiceInfo> allServices;
    private List<ProviderInfo> allProviders;
    private static final Logger logger = Logger.getLogger(DashboardController.class.getName());

    @FXML
    private void initialize() {
        logger.info("Initializing DashboardController");
        
        // Initialize loading indicator
        loadingIndicator = new ProgressIndicator();
        loadingIndicator.setVisible(false);
        StackPane.setAlignment(loadingIndicator, Pos.CENTER);
        
        // Set initial page
        setActiveNavButton(navHome);
        loadHomePage();
        
        // Initialize search and filter
        setupSearchAndFilter();
        
        // Update welcome message
        welcomeLabel.setText("Welcome, " + currentUser + "!");
    }
    
    private void setupSearchAndFilter() {
        // Initialize category filter if it exists
        if (categoryFilter != null) {
            categoryFilter.getItems().addAll("All Categories", "Home Services", "Auto Services",
                                          "Health & Fitness", "Education", "Technology");
            categoryFilter.setValue("All Categories");
        }
        
        // Add search listener if searchField exists
        if (searchField != null) {
            searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                if (navServices != null && navServices.equals(activeNavButton)) {
                    filterServices();
                }
            });
        }
        
        // Add category filter listener if categoryFilter exists
        if (categoryFilter != null) {
            categoryFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
                if (navServices != null && navServices.equals(activeNavButton)) {
                    filterServices();
                }
            });
        }
    }
    
    private void showLoading(boolean show) {
        loadingIndicator.setVisible(show);
        loadingIndicator.setManaged(show);
    }
    
    private void filterServices() {
        if (allServices == null) {
            allServices = getSampleServices();
        }
        
        String searchText = searchField.getText().toLowerCase();
        String selectedCategory = categoryFilter.getValue();
        
        List<ServiceInfo> filteredServices = allServices.stream()
            .filter(service -> 
                (selectedCategory.equals("All Categories") || 
                 service.getCategory().equals(selectedCategory)) &&
                (searchText.isEmpty() || 
                 service.getName().toLowerCase().contains(searchText) ||
                 service.getDescription().toLowerCase().contains(searchText))
            )
            .collect(Collectors.toList());
        
        displayServices(filteredServices);
    }
    
    private void displayServices(List<ServiceInfo> services) {
        GridPane servicesGrid = new GridPane();
        servicesGrid.setHgap(20);
        servicesGrid.setVgap(20);
        servicesGrid.setPadding(new Insets(20, 0, 0, 0));
        
        int col = 0, row = 0;
        for (ServiceInfo service : services) {
            VBox serviceCard = createServiceCard(service);
            servicesGrid.add(serviceCard, col, row);
            
            col++;
            if (col >= 3) {
                col = 0;
                row++;
            }
        }
        
        // Clear existing content and add new content with loading indicator
        mainContent.getChildren().clear();
        StackPane contentWrapper = new StackPane(servicesGrid, loadingIndicator);
        mainContent.getChildren().add(contentWrapper);
    }
    
    private void loadServicesData() {
        showLoading(true);
        
        // Simulate API call delay
        new Thread(() -> {
            try {
                // In a real app, this would be an API call
                Thread.sleep(500);
                
                Platform.runLater(() -> {
                    allServices = getSampleServices();
                    filterServices();
                    showLoading(false);
                });
            } catch (InterruptedException e) {
                Platform.runLater(() -> {
                    showAlert("Error", "Failed to load services. Please try again.");
                    showLoading(false);
                    logger.log(Level.SEVERE, "Error loading services", e);                });
            }
        }).start();
    }
    
    // Navigation handlers
    @FXML
    private void handleHomeNav() {
        setActiveNavButton(navHome);
        loadHomePage();
    }

    @FXML
    private void handleServicesNav() {
        setActiveNavButton(navServices);
        loadSearchFilterPage();
    }

    @FXML
    private void handleProvidersNav() {
        setActiveNavButton(navProviders);
        loadProvidersPage();
    }

    @FXML
    private void handleBookingsNav() {
        setActiveNavButton(navBookings);
        loadBookingsPage();
    }

    @FXML
    private void handleProfileNav() {
        setActiveNavButton(navProfile);
        loadProfilePage();
    }

    @FXML
    private void handleLogout() {
        try {
            Stage stage = (Stage) dashboardContainer.getScene().getWindow();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 600, 700);

            String css = getClass().getResource("/css/app.css") != null ?
                    getClass().getResource("/css/app.css").toExternalForm() : null;
            if (css != null) {
                scene.getStylesheets().add(css);
            }

            stage.setScene(scene);
            stage.setTitle("Local Service Finder - Login");
            System.out.println("Logged out successfully");

        } catch (IOException e) {
            System.err.println("Failed to logout: " + e.getMessage());
        }
    }

    private void setActiveNavButton(Button button) {
        // Remove active class from previous button
        if (activeNavButton != null) {
            activeNavButton.getStyleClass().remove("active");
        }

        // Add active class to current button
        button.getStyleClass().add("active");
        activeNavButton = button;
    }

    private void loadHomePage() {
        pageTitle.setText("Dashboard");
        mainContent.getChildren().clear();

        // Create overview cards
        HBox statsContainer = new HBox(20);
        statsContainer.setPadding(new Insets(20, 0, 20, 0));

        statsContainer.getChildren().addAll(
                createStatsCard("Available Services", "24", "#4CAF50"),
                createStatsCard("Service Providers", "156", "#2196F3"),
                createStatsCard("Active Bookings", "8", "#FF9800"),
                createStatsCard("Completed Jobs", "342", "#9C27B0")
        );

        // Quick actions
        VBox quickActions = new VBox(15);
        quickActions.setPadding(new Insets(20, 0, 0, 0));

        Label quickTitle = new Label("Quick Actions");
        quickTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        HBox actionButtons = new HBox(15);
        actionButtons.getChildren().addAll(
                createActionButton("Find Services", this::handleServicesNav),
                createActionButton("View Providers", this::handleProvidersNav),
                createActionButton("My Bookings", this::handleBookingsNav)
        );

        quickActions.getChildren().addAll(quickTitle, actionButtons);

        mainContent.getChildren().addAll(statsContainer, quickActions);
    }

    private void loadSearchFilterPage() {
        try {
            pageTitle.setText("Find Services");
            mainContent.getChildren().clear();

            // Load the search and filter interface
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/search-filter.fxml"));
            VBox searchFilterPane = fxmlLoader.load();
            mainContent.getChildren().add(searchFilterPane);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load search filter page", e);
            // Fallback to basic services page
            loadBasicServicesPage();
        }
    }

    private void loadBasicServicesPage() {
        pageTitle.setText("Services");
        mainContent.getChildren().clear();
        
        // Search and filter controls
        HBox searchContainer = new HBox(10);
        searchContainer.setStyle("-fx-alignment: center-left; -fx-padding: 0 0 20 0;");
        
        searchField = new TextField();
        searchField.setPromptText("Search services...");
        searchField.setPrefWidth(300);
        searchField.getStyleClass().add("search-field");
        
        Button searchBtn = new Button("Search");
        searchBtn.getStyleClass().add("search-button");
        searchBtn.setOnAction(e -> filterServices());
        
        categoryFilter = new ComboBox<>();
        setupSearchAndFilter();
        
        searchContainer.getChildren().addAll(searchField, searchBtn, categoryFilter);
        
        // Add loading indicator
        StackPane contentWrapper = new StackPane();
        contentWrapper.getChildren().add(loadingIndicator);
        
        mainContent.getChildren().addAll(searchContainer, contentWrapper);
        
        // Load data
        loadServicesData();
    }

    private void loadProvidersPage() {
        pageTitle.setText("Service Providers");
        mainContent.getChildren().clear();

        // Providers list
        VBox providersList = new VBox(15);
        providersList.setPadding(new Insets(20, 0, 0, 0));

        List<ProviderInfo> providers = getSampleProviders();

        for (ProviderInfo provider : providers) {
            HBox providerCard = createProviderCard(provider);
            providersList.getChildren().add(providerCard);
        }

        ScrollPane scrollPane = new ScrollPane(providersList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        mainContent.getChildren().add(scrollPane);
    }

    private void loadBookingsPage() {
        pageTitle.setText("My Bookings");
        mainContent.getChildren().clear();

        // Booking filters
        HBox filtersContainer = new HBox(15);
        filtersContainer.setStyle("-fx-alignment: center-left; -fx-padding: 0 0 20 0;");

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Bookings", "Pending", "Confirmed", "In Progress", "Completed", "Cancelled");
        statusFilter.setValue("All Bookings");

        Button addBookingBtn = new Button("New Booking");
        addBookingBtn.getStyleClass().add("primary-button");
        addBookingBtn.setOnAction(e -> showNewBookingDialog());

        filtersContainer.getChildren().addAll(statusFilter, addBookingBtn);

        // Bookings table
        TableView<BookingInfo> bookingsTable = createBookingsTable();

        mainContent.getChildren().addAll(filtersContainer, bookingsTable);
    }

    private void loadProfilePage() {
        pageTitle.setText("Profile Settings");
        mainContent.getChildren().clear();

        VBox profileContainer = new VBox(20);
        profileContainer.setPadding(new Insets(20, 0, 0, 0));

        // Profile info form
        GridPane profileForm = new GridPane();
        profileForm.setHgap(20);
        profileForm.setVgap(15);
        profileForm.getStyleClass().add("form-container");

        // Form fields
        profileForm.add(new Label("Full Name:"), 0, 0);
        profileForm.add(new TextField("John Doe"), 1, 0);

        profileForm.add(new Label("Email:"), 0, 1);
        profileForm.add(new TextField("john.doe@email.com"), 1, 1);

        profileForm.add(new Label("Phone:"), 0, 2);
        profileForm.add(new TextField("+1 234 567 8900"), 1, 2);

        profileForm.add(new Label("Address:"), 0, 3);
        profileForm.add(new TextArea("123 Main Street\nCity, State 12345"), 1, 3);

        Button saveBtn = new Button("Save Changes");
        saveBtn.getStyleClass().add("primary-button");
        profileForm.add(saveBtn, 1, 4);

        profileContainer.getChildren().add(profileForm);
        mainContent.getChildren().add(profileContainer);
    }

    // Helper methods for creating UI components
    private VBox createStatsCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.getStyleClass().add("service-card");
        card.setPrefSize(200, 100);
        card.setStyle("-fx-alignment: center;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");

        card.getChildren().addAll(valueLabel, titleLabel);
        return card;
    }

    private Button createActionButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("secondary-button");
        button.setOnAction(e -> action.run());
        return button;
    }

    private VBox createServiceCard(ServiceInfo service) {
        VBox card = new VBox(10);
        card.getStyleClass().add("service-card");
        card.setPrefSize(300, 200);

        Label titleLabel = new Label(service.getName());
        titleLabel.getStyleClass().add("service-title");

        Label descLabel = new Label(service.getDescription());
        descLabel.getStyleClass().add("service-description");
        descLabel.setWrapText(true);

        HBox ratingBox = new HBox(10);
        ratingBox.setStyle("-fx-alignment: center-left;");

        Label ratingLabel = new Label("★★★★☆ " + service.getRating());
        ratingLabel.getStyleClass().add("service-rating");

        Label priceLabel = new Label("$" + service.getPrice());
        priceLabel.getStyleClass().add("service-price");

        ratingBox.getChildren().addAll(ratingLabel, new Label(" | "), priceLabel);

        Button bookBtn = new Button("Book Now");
        bookBtn.getStyleClass().add("primary-button");
        bookBtn.setOnAction(e -> showBookingDialog(service));

        card.getChildren().addAll(titleLabel, descLabel, ratingBox, bookBtn);
        return card;
    }

    private HBox createProviderCard(ProviderInfo provider) {
        HBox card = new HBox(20);
        card.getStyleClass().add("service-card");
        card.setPrefHeight(120);
        card.setStyle("-fx-alignment: center-left;");

        VBox infoBox = new VBox(8);

        Label nameLabel = new Label(provider.getName());
        nameLabel.getStyleClass().add("service-title");

        Label categoryLabel = new Label(provider.getCategory());
        categoryLabel.getStyleClass().add("service-description");

        Label ratingLabel = new Label("★★★★★ " + provider.getRating() + " (" + provider.getReviews() + " reviews)");
        ratingLabel.getStyleClass().add("service-rating");

        Label statusLabel = new Label(provider.getStatus());
        statusLabel.getStyleClass().add(getStatusClass(provider.getStatus()));

        infoBox.getChildren().addAll(nameLabel, categoryLabel, ratingLabel, statusLabel);

        VBox actionBox = new VBox(10);
        actionBox.setStyle("-fx-alignment: center;");

        Button contactBtn = new Button("Contact");
        contactBtn.getStyleClass().add("secondary-button");
        contactBtn.setOnAction(e -> showAlert("Contact", "Contact feature coming soon!"));

        Button viewBtn = new Button("View Profile");
        viewBtn.getStyleClass().add("primary-button");
        viewBtn.setOnAction(e -> showAlert("Profile", "Provider profile feature coming soon!"));

        actionBox.getChildren().addAll(contactBtn, viewBtn);

        HBox.setHgrow(infoBox, Priority.ALWAYS);
        card.getChildren().addAll(infoBox, actionBox);

        return card;
    }

    private TableView<BookingInfo> createBookingsTable() {
        TableView<BookingInfo> table = new TableView<>();
        table.setPrefHeight(400);

        TableColumn<BookingInfo, String> serviceCol = new TableColumn<>("Service");
        serviceCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getService()));
        serviceCol.setPrefWidth(150);

        TableColumn<BookingInfo, String> providerCol = new TableColumn<>("Provider");
        providerCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProvider()));
        providerCol.setPrefWidth(150);

        TableColumn<BookingInfo, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));
        dateCol.setPrefWidth(100);

        TableColumn<BookingInfo, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTime()));
        timeCol.setPrefWidth(80);

        TableColumn<BookingInfo, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        statusCol.setPrefWidth(100);

        TableColumn<BookingInfo, String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data -> new SimpleStringProperty("$" + data.getValue().getPrice()));
        priceCol.setPrefWidth(80);

        table.getColumns().addAll(serviceCol, providerCol, dateCol, timeCol, statusCol, priceCol);

        // Add sample booking data
        table.getItems().addAll(getSampleBookings());

        return table;
    }

    // Sample data methods
    private List<ServiceInfo> getSampleServices() {
        List<ServiceInfo> services = new ArrayList<>();
        services.add(new ServiceInfo("House Cleaning", "Professional home cleaning service", "Home Services", 4.8, 75));
        services.add(new ServiceInfo("Plumbing Repair", "Expert plumbing solutions", "Home Services", 4.6, 120));
        services.add(new ServiceInfo("Electrical Work", "Licensed electrical services", "Home Services", 4.9, 150));
        services.add(new ServiceInfo("Lawn Care", "Complete lawn maintenance", "Home Services", 4.5, 60));
        services.add(new ServiceInfo("Pet Grooming", "Professional pet care", "Pet Services", 4.7, 80));
        services.add(new ServiceInfo("Tutoring", "Math and Science tutoring", "Education", 4.8, 45));
        return services;
    }

    private List<ProviderInfo> getSampleProviders() {
        List<ProviderInfo> providers = new ArrayList<>();
        providers.add(new ProviderInfo("Clean Masters", "House Cleaning", 4.9, 156, "Available"));
        providers.add(new ProviderInfo("Fix-It Pro", "Plumbing & Electrical", 4.7, 203, "Busy"));
        providers.add(new ProviderInfo("Green Thumb Landscaping", "Lawn Care", 4.6, 89, "Available"));
        providers.add(new ProviderInfo("Paws & Claws", "Pet Services", 4.8, 174, "Available"));
        providers.add(new ProviderInfo("Tech Tutor", "Education", 4.9, 92, "Offline"));
        return providers;
    }

    private List<BookingInfo> getSampleBookings() {
        List<BookingInfo> bookings = new ArrayList<>();
        bookings.add(new BookingInfo("House Cleaning", "Clean Masters", "2025-08-18", "10:00 AM", "Confirmed", 75));
        bookings.add(new BookingInfo("Plumbing Repair", "Fix-It Pro", "2025-08-20", "2:00 PM", "Pending", 120));
        bookings.add(new BookingInfo("Lawn Care", "Green Thumb", "2025-08-17", "9:00 AM", "Completed", 60));
        bookings.add(new BookingInfo("Pet Grooming", "Paws & Claws", "2025-08-19", "11:00 AM", "In Progress", 80));
        return bookings;
    }

    private String getStatusClass(String status) {
        switch (status.toLowerCase()) {
            case "available": return "status-available";
            case "busy": return "status-busy";
            case "offline": return "status-offline";
            default: return "status-offline";
        }
    }

    private void showBookingDialog(ServiceInfo service) {
        showAlert("Book Service", "Booking " + service.getName() + " for $" + service.getPrice() +
                "\nBooking system will be implemented soon!");
    }

    private void showNewBookingDialog() {
        showAlert("New Booking", "New booking creation feature coming soon!");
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
        private String name, description, category;
        private double rating;
        private int price;

        public ServiceInfo(String name, String description, double rating, int price) {
            this(name, description, "General", rating, price);
        }

        public ServiceInfo(String name, String description, String category, double rating, int price) {
            this.name = name;
            this.description = description;
            this.category = category;
            this.rating = rating;
            this.price = price;
        }

        // Getters
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getCategory() { return category; }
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

    public static class BookingInfo {
        private String service, provider, date, time, status;
        private int price;

        public BookingInfo(String service, String provider, String date, String time, String status, int price) {
            this.service = service;
            this.provider = provider;
            this.date = date;
            this.time = time;
            this.status = status;
            this.price = price;
        }

        // Getters
        public String getService() { return service; }
        public String getProvider() { return provider; }
        public String getDate() { return date; }
        public String getTime() { return time; }
        public String getStatus() { return status; }
        public int getPrice() { return price; }
    }
}