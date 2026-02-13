package com.airtribe.meditrack.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Abstract base class for all medical entities.
 * Demonstrates abstraction with abstract methods and concrete helpers.
 */
public abstract class MedicalEntity implements Serializable {

    private String id;
    private LocalDateTime createdAt;

    // Static counter — demonstrates static variable and block
    private static int totalEntitiesCreated = 0;

    // Static block to initialize counter metadata
    static {
        System.out.println("[MedicalEntity] Static block initialized. Entity tracking enabled.");
    }

    // Default constructor
    protected MedicalEntity() {
        this.createdAt = LocalDateTime.now();
        totalEntitiesCreated++;
    }

    // Parameterized constructor — constructor chaining with this()
    protected MedicalEntity(String id) {
        this(); // chains to default constructor
        this.id = id;
    }

    // --- Abstract methods ---
    public abstract String getEntityType();
    public abstract String getSummary();

    // --- Concrete methods ---
    public String getFormattedDate() {
        if (createdAt == null) return "N/A";
        return createdAt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }

    // --- Getters and Setters ---
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public static int getTotalEntitiesCreated() {
        return totalEntitiesCreated;
    }

    @Override
    public String toString() {
        return getEntityType() + " [ID=" + id + ", Created=" + getFormattedDate() + "]";
    }
}
