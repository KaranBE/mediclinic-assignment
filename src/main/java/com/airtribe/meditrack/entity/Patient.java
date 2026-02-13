package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Searchable;
import java.util.ArrayList;
import java.util.List;

/**
 * Patient entity - extends Person, implements Searchable, Cloneable.
 * Demonstrates:
 *  - Inheritance with super/this/constructor chaining
 *  - Deep copy via Cloneable
 *  - Polymorphism: overloaded searchPatient() by ID / name / age
 */
public class Patient extends Person implements Searchable, Cloneable {

    private List<String> medicalHistory;
    private List<String> symptoms;

    // Default constructor
    public Patient() {
        super();
        this.medicalHistory = new ArrayList<>();
        this.symptoms = new ArrayList<>();
    }

    // Full constructor
    public Patient(String id, String name, int age, String gender, String phone, String email) {
        super(id, name, age, gender, phone, email);
        this.medicalHistory = new ArrayList<>();
        this.symptoms = new ArrayList<>();
    }

    // --- Searchable implementation ---
    @Override
    public boolean search(String keyword) {
        return matchesKeyword(getName(), keyword) ||
               matchesKeyword(getId(), keyword) ||
               matchesKeyword(getPhone(), keyword);
    }

    // --- Polymorphism: Overloaded searchPatient methods ---

    /**
     * Search by patient ID (exact match).
     */
    public static boolean searchPatient(Patient patient, String id) {
        return patient.getId() != null && patient.getId().equalsIgnoreCase(id);
    }

    /**
     * Search by patient name (partial match).
     */
    public static boolean searchPatientByName(Patient patient, String name) {
        return patient.getName() != null &&
               patient.getName().toLowerCase().contains(name.toLowerCase());
    }

    /**
     * Search by patient age (exact match).
     */
    public static boolean searchPatient(Patient patient, int age) {
        return patient.getAge() == age;
    }

    // --- Deep Copy (Cloneable) ---
    /**
     * Deep copy — clones the nested lists (medicalHistory, symptoms) so
     * modifications to the clone do not affect the original.
     */
    @Override
    public Patient clone() {
        try {
            Patient cloned = (Patient) super.clone();
            // Deep copy mutable fields
            cloned.medicalHistory = new ArrayList<>(this.medicalHistory);
            cloned.symptoms = new ArrayList<>(this.symptoms);
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported for Patient", e);
        }
    }

    // --- Helpers ---
    public void addMedicalHistory(String entry) {
        this.medicalHistory.add(entry);
    }

    public void addSymptom(String symptom) {
        this.symptoms.add(symptom);
    }

    public void clearSymptoms() {
        this.symptoms.clear();
    }

    // --- Getters and Setters ---
    public List<String> getMedicalHistory() {
        return new ArrayList<>(medicalHistory);
    }

    public void setMedicalHistory(List<String> medicalHistory) {
        this.medicalHistory = new ArrayList<>(medicalHistory);
    }

    public List<String> getSymptoms() {
        return new ArrayList<>(symptoms);
    }

    public void setSymptoms(List<String> symptoms) {
        this.symptoms = new ArrayList<>(symptoms);
    }

    // --- Overridden methods ---
    @Override
    public String getEntityType() {
        return "Patient";
    }

    @Override
    public String getSummary() {
        return getName() + " (Age: " + getAge() + ") — Symptoms: " +
               (symptoms.isEmpty() ? "None" : String.join(", ", symptoms));
    }

    @Override
    public String toString() {
        return "Patient [ID=" + getId() + ", Name=" + getName() +
               ", Age=" + getAge() + ", Gender=" + getGender() +
               ", Phone=" + getPhone() +
               ", Symptoms=" + (symptoms.isEmpty() ? "None" : String.join(", ", symptoms)) + "]";
    }
}
