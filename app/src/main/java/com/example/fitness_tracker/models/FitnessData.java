package com.example.fitness_tracker.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "fitness_data")
public class FitnessData {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private long timestamp;
    private int steps;
    private double distance; // in kilometers
    private double calories;
    private String date; // Format: yyyy-MM-dd
    
    public FitnessData() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public FitnessData(int steps, double distance, double calories, String date) {
        this.timestamp = System.currentTimeMillis();
        this.steps = steps;
        this.distance = distance;
        this.calories = calories;
        this.date = date;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public int getSteps() {
        return steps;
    }
    
    public void setSteps(int steps) {
        this.steps = steps;
    }
    
    public double getDistance() {
        return distance;
    }
    
    public void setDistance(double distance) {
        this.distance = distance;
    }
    
    public double getCalories() {
        return calories;
    }
    
    public void setCalories(double calories) {
        this.calories = calories;
    }
    
    public String getDate() {
        return date;
    }
    
    public void setDate(String date) {
        this.date = date;
    }
}
