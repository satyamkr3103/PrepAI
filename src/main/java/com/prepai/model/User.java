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
        this.passwordHash = passwordHash;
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

    public User withoutPasswordHash() {
        return new User(this.id, this.fullName, this.email, null, this.createdAt);
    }

    public String getInitials() {
        if (fullName.isEmpty()) {
            return "U";
        }
        String[] parts = fullName.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    public String getFirstName() {
        if (fullName.isEmpty()) {
            return "";
        }
        String[] parts = fullName.split("\\s+");
        return parts[0];
    }
}
