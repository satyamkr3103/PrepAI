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
        if (!isValidFullName(fullName)) {
            throw new ValidationException("name", Messages.NAME_REQUIRED);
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
        if (!isValidEmail(email)) {
            throw new ValidationException("email", Messages.EMAIL_INVALID);
        }
    }

    public static void validatePassword(String password) throws ValidationException {
        if (password == null || !PasswordRules.isValid(password)) {
            throw new ValidationException("password", Messages.PASSWORD_INVALID);
        }
    }

    public static void validatePasswordConfirmation(String password, String confirmPassword) throws ValidationException {
        if (confirmPassword == null || !confirmPassword.equals(password)) {
            throw new ValidationException("confirm", Messages.PASSWORDS_DONT_MATCH);
        }
    }

    private Validator() {
    }
}