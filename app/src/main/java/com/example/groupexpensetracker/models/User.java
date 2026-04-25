package com.example.groupexpensetracker.models;

public class User {
    private int id;
    private String email;       // Gmail address used for login
    private String password;
    private String fullName;
    private String createdAt;

    public User() {}

    public User(String email, String password, String fullName, String createdAt) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getCreatedAt() { return createdAt; }

    public void setId(int id) { this.id = id; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
