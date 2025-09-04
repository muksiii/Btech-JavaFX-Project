package com.localservicefinder.models;

public class ServiceInfo {
    private String name;
    private String description;
    private String category;
    private String location;
    private double price;
    private double rating;
    private int reviewCount;
    private boolean instantBooking;
    private boolean verifiedProvider;
    private boolean emergencyService;

    // Constructor
    public ServiceInfo(String name, String description, String category, String location,
                       double price, double rating, int reviewCount,
                       boolean instantBooking, boolean verifiedProvider, boolean emergencyService) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.location = location;
        this.price = price;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.instantBooking = instantBooking;
        this.verifiedProvider = verifiedProvider;
        this.emergencyService = emergencyService;
    }

    // Getters and Setters for all fields
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public boolean isInstantBooking() { return instantBooking; }
    public void setInstantBooking(boolean instantBooking) { this.instantBooking = instantBooking; }

    public boolean isVerifiedProvider() { return verifiedProvider; }
    public void setVerifiedProvider(boolean verifiedProvider) { this.verifiedProvider = verifiedProvider; }

    public boolean isEmergencyService() { return emergencyService; }
    public void setEmergencyService(boolean emergencyService) { this.emergencyService = emergencyService; }
}