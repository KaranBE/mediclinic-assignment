package com.airtribe.meditrack.entity;

/**
 * Enum representing medical specializations for doctors.
 * Used instead of raw strings for type safety.
 */
public enum Specialization {
    GENERAL("General Medicine"),
    CARDIOLOGY("Cardiology"),
    DERMATOLOGY("Dermatology"),
    ORTHOPEDICS("Orthopedics"),
    PEDIATRICS("Pediatrics"),
    NEUROLOGY("Neurology"),
    ENT("Ear, Nose & Throat"),
    OPHTHALMOLOGY("Ophthalmology");

    private final String displayName;

    Specialization(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
