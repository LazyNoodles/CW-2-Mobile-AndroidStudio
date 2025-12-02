package com.example.hikeapplication;

public class Hike {
    private int id;
    private String name;
    private String location;
    private String date;
    private String parking;
    private double length;
    private String difficulty;
    private String description;
    private String weather;
    private Integer hikers;
    private String createdAt;

    // Constructor
    public Hike(int id, String name, String location, String date, String parking,
                double length, String difficulty, String description, String weather,
                Integer hikers, String createdAt) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.date = date;
        this.parking = parking;
        this.length = length;
        this.difficulty = difficulty;
        this.description = description;
        this.weather = weather;
        this.hikers = hikers;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public String getParking() { return parking; }
    public double getLength() { return length; }
    public String getDifficulty() { return difficulty; }
    public String getDescription() { return description; }
    public String getWeather() { return weather; }
    public Integer getHikers() { return hikers; }
    public String getCreatedAt() { return createdAt; }

    // For displaying in list
    public String getFormattedLength() {
        return String.format("%.1f km", length);
    }

    public String getFormattedHikers() {
        return hikers != null ? hikers + " hikers" : "Hikers not specified";
    }
}
