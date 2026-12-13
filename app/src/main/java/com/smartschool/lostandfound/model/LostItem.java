package com.smartschool.lostandfound.model;

public class LostItem {

    private String itemName;
    private String category;
    private String location;
    private String dateLost;
    private String description;

    private String userId;
    private long timestamp;

    private double latitude;
    private double longitude;

    // URL of the image stored in Firebase Storage
    private String imageUrl;

    // Empty constructor required by Firestore
    public LostItem() {
    }

    public LostItem(String itemName,
                    String category,
                    String location,
                    String dateLost,
                    String description,
                    String userId,
                    long timestamp) {
        this.itemName = itemName;
        this.category = category;
        this.location = location;
        this.dateLost = dateLost;
        this.description = description;
        this.userId = userId;
        this.timestamp = timestamp;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDateLost() {
        return dateLost;
    }

    public void setDateLost(String dateLost) {
        this.dateLost = dateLost;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUserId() {
        return userId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}

