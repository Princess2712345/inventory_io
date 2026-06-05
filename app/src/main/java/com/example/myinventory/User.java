package com.example.myinventory;

public class User {
    private String id;
    private String name;
    private String role;
    private String username;
    private String email;

    public User(String id, String name, String role, String username, String email) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.username = username;
        this.email = email;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }

    public String getDetailsText() {
        return "Name: " + name
                + "\nUsername: " + (username == null || username.isEmpty() ? "—" : username)
                + "\nEmail: " + (email == null || email.isEmpty() ? "—" : email)
                + "\nRole: " + role;
    }
}
