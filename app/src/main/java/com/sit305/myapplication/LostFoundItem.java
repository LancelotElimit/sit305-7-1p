package com.sit305.myapplication;

public class LostFoundItem {

    private final int id;
    private final String type;
    private final String name;
    private final String phone;
    private final String description;
    private final String category;
    private final String dateTime;
    private final String location;
    private final String imageUri;
    private final Double latitude;
    private final Double longitude;

    public LostFoundItem(int id, String type, String name, String phone, String description,
                         String category, String dateTime, String location, String imageUri,
                         Double latitude, Double longitude) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.phone = phone;
        this.description = description;
        this.category = category;
        this.dateTime = dateTime;
        this.location = location;
        this.imageUri = imageUri;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String getLocation() {
        return location;
    }

    public String getImageUri() {
        return imageUri;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}
