package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

import java.util.regex.Pattern;

/**
 * Centralized validation utility.
 * All field-level validations are performed here.
 * Throws InvalidDataException on failure.
 */
public final class Validator {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN =
        Pattern.compile("^\\d{10}$");
    private static final Pattern NAME_PATTERN =
        Pattern.compile("^[A-Za-z\\s]{2,50}$");

    private Validator() {
        // utility class
    }

    public static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidDataException("Name cannot be null or empty.");
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new InvalidDataException("Name must be 2-50 alphabetic characters: " + name);
        }
    }

    public static void validateAge(int age) {
        if (age < 0 || age > 150) {
            throw new InvalidDataException("Age must be between 0 and 150: " + age);
        }
    }

    public static void validatePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new InvalidDataException("Phone number cannot be null or empty.");
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new InvalidDataException("Phone must be a 10-digit number: " + phone);
        }
    }

    public static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidDataException("Email cannot be null or empty.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new InvalidDataException("Invalid email format: " + email);
        }
    }

    public static void validateNotNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new InvalidDataException(fieldName + " cannot be null.");
        }
    }

    public static void validatePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new InvalidDataException(fieldName + " must be positive: " + value);
        }
    }

    public static void validateGender(String gender) {
        if (gender == null || gender.isBlank()) {
            throw new InvalidDataException("Gender cannot be null or empty.");
        }
        String g = gender.toUpperCase();
        if (!g.equals("M") && !g.equals("F") && !g.equals("MALE") &&
            !g.equals("FEMALE") && !g.equals("OTHER")) {
            throw new InvalidDataException("Gender must be M/F/Male/Female/Other: " + gender);
        }
    }
}
