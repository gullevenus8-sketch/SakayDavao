package com.example.sakaydabaw;

public class Driver {
    private String name;
    private String vehicle;
    private float rating;
    private String distance;

    public Driver(String name, String vehicle, float rating, String distance) {
        this.name = name;
        this.vehicle = vehicle;
        this.rating = rating;
        this.distance = distance;
    }

    public String getName() { return name; }
    public String getVehicle() { return vehicle; }
    public float getRating() { return rating; }
    public String getDistance() { return distance; }
}