package com.prepai.model;

import java.util.Objects;

public class User {

    private final int id;
    private final String fullName;
    private final String email;
    private final String passwordHash;
    private final String createdAt;

    public User(int id, String fullName, String email, String passwordHash, String createdAt) {
        this.id = id;
        this.fullName = Objects.requireNonNull(fullName, "Full name cannot be null").trim();
        this.email = Objects.requireNonNull(email, "Email cannot be null").trim();
        this.passwordHash = Objects.requireNonNull(passwordHash, "Password hash cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created at timestamp cannot be null");
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}

