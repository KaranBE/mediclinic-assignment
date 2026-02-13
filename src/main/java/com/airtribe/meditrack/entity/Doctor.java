package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Searchable;
import java.util.ArrayList;
import java.util.List;

/**
 * Doctor entity - extends Person, implements Searchable.
 * Demonstrates inheritance (super, this, constructor chaining) and polymorphism.
 */
public class Doctor extends Person implements Searchable {

    private Specialization specialization;
    private double consultationFee;
    private List<String> availableSlots;

    // Default constructor
    public Doctor() {
        super();
        this.availableSlots = new ArrayList<>();
    }

    // Full constructor — uses super() for constructor chaining
    public Doctor(String id, String name, int age, String gender, String phone, String email,
                  Specialization specialization, double consultationFee) {
        super(id, name, age, gender, phone, email);
        this.specialization = specialization;
        this.consultationFee = consultationFee;
        this.availableSlots = new ArrayList<>(List.of(
            "09:00", "09:30", "10:00", "10:30", "11:00",
            "14:00", "14:30", "15:00", "15:30", "16:00"
        ));
    }

    // --- Searchable implementation ---
    @Override
    public boolean search(String keyword) {
        return matchesKeyword(getName(), keyword) ||
               matchesKeyword(specialization.getDisplayName(), keyword) ||
               matchesKeyword(getId(), keyword);
    }

    // --- Polymorphism: Overloaded search methods ---

    /**
     * Search by specialization enum.
     */
    public boolean search(Specialization spec) {
        return this.specialization == spec;
    }

    /**
     * Search by fee range.
     */
    public boolean search(double minFee, double maxFee) {
        return this.consultationFee >= minFee && this.consultationFee <= maxFee;
    }

    // --- Slot management ---
    public void removeSlot(String slot) {
        availableSlots.remove(slot);
    }

    public void addSlot(String slot) {
        if (!availableSlots.contains(slot)) {
            availableSlots.add(slot);
        }
    }

    // --- Getters and Setters ---
    public Specialization getSpecialization() {
        return specialization;
    }

    public void setSpecialization(Specialization specialization) {
        this.specialization = specialization;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    public List<String> getAvailableSlots() {
        return new ArrayList<>(availableSlots); // defensive copy
    }

    public void setAvailableSlots(List<String> availableSlots) {
        this.availableSlots = new ArrayList<>(availableSlots);
    }

    // --- Overridden methods ---
    @Override
    public String getEntityType() {
        return "Doctor";
    }

    @Override
    public String getSummary() {
        return "Dr. " + getName() + " (" + specialization.getDisplayName() +
               ") — Fee: ₹" + String.format("%.2f", consultationFee);
    }

    @Override
    public String toString() {
        return "Doctor [ID=" + getId() + ", Name=Dr. " + getName() +
               ", Specialization=" + specialization.getDisplayName() +
               ", Fee=₹" + String.format("%.2f", consultationFee) +
               ", Slots=" + availableSlots.size() + "]";
    }
}
