package com.prepai.util;

import com.prepai.exception.ValidationException;

import java.util.regex.Pattern;

public final class Validator {

    public static final int MAX_NAME_LENGTH = 80;
    public static final int MAX_EMAIL_LENGTH = 254;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public static boolean isValidFullName(String fullName) {
        if (fullName == null) {
            return false;
        }
        String trimmed = fullName.trim();
        return !trimmed.isEmpty() && trimmed.length() <= MAX_NAME_LENGTH;
    }

    public static void validateFullName(String fullName) throws ValidationException {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ValidationException("name", "Full name is required.");
        }
        if (fullName.trim().length() > MAX_NAME_LENGTH) {
            throw new ValidationException("name", "Full name cannot exceed " + MAX_NAME_LENGTH + " characters.");
        }
    }

    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String trimmed = email.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_EMAIL_LENGTH) {
            return false;
        }
        return EMAIL_PATTERN.matcher(trimmed).matches();
    }

    public static void validateEmail(String email) throws ValidationException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("email", "Email address is required.");
        }
        String trimmed = email.trim();
        if (trimmed.length() > MAX_EMAIL_LENGTH) {
            throw new ValidationException("email", "Email cannot exceed " + MAX_EMAIL_LENGTH + " characters.");
        }
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("email", "Enter a valid email address (e.g. student@university.edu).");
        }
    }

    public static void validatePassword(String password) throws ValidationException {
        if (password == null || password.isEmpty()) {
            throw new ValidationException("password", "Password is required.");
        }
        if (!PasswordRules.hasMinLength(password)) {
            throw new ValidationException("password", "Password must be at least " + PasswordRules.MIN_LENGTH + " characters.");
        }
        if (!PasswordRules.hasDigit(password)) {
            throw new ValidationException("password", "Password must contain at least one digit.");
        }
        if (!PasswordRules.hasUppercase(password)) {
            throw new ValidationException("password", "Password must contain at least one uppercase letter.");
        }
    }

    public static void validatePasswordConfirmation(String password, String confirmPassword) throws ValidationException {
        if (confirmPassword == null || confirmPassword.isEmpty()) {
            throw new ValidationException("confirm", "Please confirm your password.");
        }
        if (!confirmPassword.equals(password)) {
            throw new ValidationException("confirm", "Passwords do not match.");
        }
    }

    private Validator() {
    }
}

