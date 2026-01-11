package com.project.demo.models;
//BTW we barley talk about this file, Is it useful or serve a purpose?
import java.time.Instant;
import java.util.UUID;

public class User {
    private final UUID id;
    private final String username;
    private final String email;
    private final Instant createdAt;

    // Constructor that REQUIRES these fields
    public User(UUID id, String username, String email) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }
        
        this.id = id;
        this.username = username;
        this.email = email;
        this.createdAt = Instant.now();
    }

    // Getters
    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }
}