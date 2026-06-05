package com.example.myinventory;

public class ActivityItem {
    private String title;
    private String time;
    private String quantity;
    private String performedBy; // New field for audit logging
    private int color;          // To set the status dot color

    public ActivityItem(String title, String time, String quantity, String performedBy, int color) {
        this.title = title;
        this.time = time;
        this.quantity = quantity;
        this.performedBy = performedBy;
        this.color = color;
    }

    // Getters
    public String getTitle() { return title; }
    public String getTime() { return time; }
    public String getQuantity() { return quantity; }
    public String getPerformedBy() { return performedBy; }
    public int getColor() { return color; }
}