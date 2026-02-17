package com.club.model;

public class Branch {
    private int id;
    private String name;
    private String location;

    public Branch() {}

    public Branch(int id, String name, String location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    // This is used if you don't use a StringConverter in the ChoiceBox
    @Override
    public String toString() {
        return name;
    }
}