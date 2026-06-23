package com.aistudyplanner.app.util;

import android.text.TextUtils;

import java.util.regex.Pattern;

public class AuthValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$");

    public static ValidationResult validateEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            return ValidationResult.error("Email is required");
        }
        if (email.length() > 254) {
            return ValidationResult.error("Email is too long");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return ValidationResult.error("Please enter a valid email address");
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validatePassword(String password) {
        if (TextUtils.isEmpty(password)) {
            return ValidationResult.error("Password is required");
        }
        if (password.length() < 8) {
            return ValidationResult.error("Password must be at least 8 characters");
        }
        if (password.length() > 128) {
            return ValidationResult.error("Password is too long");
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            return ValidationResult.error("Password must contain uppercase, lowercase, digit, and special character");
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validatePasswordWithStrength(String password) {
        ValidationResult basic = validatePassword(password);
        if (!basic.isValid()) return basic;

        int strength = 0;
        if (password.length() >= 12) strength++;
        if (password.matches(".*[0-9].*")) strength++;
        if (password.matches(".*[a-z].*") && password.matches(".*[A-Z].*")) strength++;
        if (password.matches(".*[@#$%^&+=!].*")) strength++;

        String label;
        if (strength <= 1) label = "Weak";
        else if (strength == 2) label = "Fair";
        else if (strength == 3) label = "Strong";
        else label = "Very Strong";

        return ValidationResult.ok(label);
    }

    public static ValidationResult validateName(String name) {
        if (TextUtils.isEmpty(name)) {
            return ValidationResult.error("Name is required");
        }
        if (name.trim().length() < 2) {
            return ValidationResult.error("Name must be at least 2 characters");
        }
        if (name.trim().length() > 50) {
            return ValidationResult.error("Name is too long");
        }
        if (!name.matches("^[a-zA-Z\\s'-]+$")) {
            return ValidationResult.error("Name contains invalid characters");
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validateConfirmPassword(String password, String confirm) {
        if (TextUtils.isEmpty(confirm)) {
            return ValidationResult.error("Please confirm your password");
        }
        if (!password.equals(confirm)) {
            return ValidationResult.error("Passwords do not match");
        }
        return ValidationResult.ok();
    }

    public static String getFirebaseErrorMessage(Exception e) {
        String msg = e.getMessage() != null ? e.getMessage() : "";
        if (msg.contains("ERROR_INVALID_EMAIL") || msg.contains("email address is badly formatted")) {
            return "Invalid email format";
        }
        if (msg.contains("ERROR_WRONG_PASSWORD") || msg.contains("password is invalid")) {
            return "Incorrect password";
        }
        if (msg.contains("ERROR_USER_NOT_FOUND") || msg.contains("no user record")) {
            return "No account found with this email";
        }
        if (msg.contains("ERROR_EMAIL_ALREADY_IN_USE") || msg.contains("already in use")) {
            return "An account already exists with this email";
        }
        if (msg.contains("ERROR_WEAK_PASSWORD") || msg.contains("weak password")) {
            return "Password is too weak";
        }
        if (msg.contains("ERROR_USER_DISABLED") || msg.contains("user disabled")) {
            return "This account has been disabled";
        }
        if (msg.contains("ERROR_TOO_MANY_REQUESTS") || msg.contains("too many requests")) {
            return "Too many attempts. Please try again later";
        }
        if (msg.contains("ERROR_NETWORK_REQUEST_FAILED") || msg.contains("network error")) {
            return "Network error. Please check your connection";
        }
        if (msg.contains("ERROR_OPERATION_NOT_ALLOWED") || msg.contains("operation not allowed")) {
            return "This sign-in method is not enabled";
        }
        if (msg.contains("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL")) {
            return "An account already exists with a different sign-in method";
        }
        if (msg.contains("ERROR_INVALID_CREDENTIAL")) {
            return "Invalid credentials. Please try again";
        }
        return "Authentication failed. Please try again";
    }

    public static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;
        private final String strengthLabel;

        private ValidationResult(boolean valid, String errorMessage, String strengthLabel) {
            this.valid = valid;
            this.errorMessage = errorMessage;
            this.strengthLabel = strengthLabel;
        }

        public static ValidationResult ok() {
            return new ValidationResult(true, null, null);
        }

        public static ValidationResult ok(String strengthLabel) {
            return new ValidationResult(true, null, strengthLabel);
        }

        public static ValidationResult error(String message) {
            return new ValidationResult(false, message, null);
        }

        public boolean isValid() { return valid; }
        public String getErrorMessage() { return errorMessage; }
        public String getStrengthLabel() { return strengthLabel; }
    }
}
