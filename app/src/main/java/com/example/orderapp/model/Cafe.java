package com.example.orderapp.model;

public class Cafe {
    private String id;
    private String name;
    private String description;
    private String workingHours;
    private String address;
    private String phone;
    private boolean preordersEnabled;
    private boolean isActive;

    public Cafe() {}

    public Cafe(String name, String description, String workingHours) {
        this.name = name;
        this.description = description;
        this.workingHours = workingHours;
        this.preordersEnabled = true;
        this.isActive = true;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getWorkingHours() { return workingHours; }
    public void setWorkingHours(String workingHours) { this.workingHours = workingHours; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isPreordersEnabled() { return preordersEnabled; }
    public void setPreordersEnabled(boolean preordersEnabled) { this.preordersEnabled = preordersEnabled; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}