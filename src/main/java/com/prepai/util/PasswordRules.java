package com.prepai.util;

public final class PasswordRules {

    public static final int MIN_LENGTH = 8;

    public static boolean hasMinLength(String password) {
        return password != null && password.length() >= MIN_LENGTH;
    }

    public static boolean hasDigit(String password) {
        if (password == null) {
            return false;
        }
        for (int i = 0; i < password.length(); i++) {
            if (Character.isDigit(password.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasUppercase(String password) {
        if (password == null) {
            return false;
        }
        for (int i = 0; i < password.length(); i++) {
            if (Character.isUpperCase(password.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    public static boolean isValid(String password) {
        return hasMinLength(password) && hasDigit(password) && hasUppercase(password);
    }

    private PasswordRules() {
    }
}

