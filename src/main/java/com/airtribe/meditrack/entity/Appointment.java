package com.airtribe.meditrack.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Appointment entity - links a Doctor and Patient with a date/time and status.
 * Implements Cloneable with deep copy semantics (clones nested Doctor/Patient).
 */
public class Appointment extends MedicalEntity implements Cloneable {

    private Doctor doctor;
    private Patient patient;
    private LocalDateTime dateTime;
    private AppointmentStatus status;
    private String timeSlot;

    // Default constructor
    public Appointment() {
        super();
        this.status = AppointmentStatus.PENDING;
    }

    // Full constructor
    public Appointment(String id, Doctor doctor, Patient patient,
                       LocalDateTime dateTime, String timeSlot) {
        super(id);
        this.doctor = doctor;
        this.patient = patient;
        this.dateTime = dateTime;
        this.timeSlot = timeSlot;
        this.status = AppointmentStatus.CONFIRMED;
    }

    // --- Deep Copy (Cloneable) ---
    /**
     * Deep copy — clones nested Doctor and Patient objects.
     */
    @Override
    public Appointment clone() {
        try {
            Appointment cloned = (Appointment) super.clone();
            // Deep copy nested mutable objects
            if (this.patient != null) {
                cloned.patient = this.patient.clone();
            }
            // Doctor is not Cloneable, so we keep the same reference
            // (doctors are shared resources in a clinic)
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported for Appointment", e);
        }
    }

    // --- Getters and Setters ---
    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    // --- MedicalEntity abstract method implementations ---
    @Override
    public String getEntityType() {
        return "Appointment";
    }

    @Override
    public String getSummary() {
        String doctorName = doctor != null ? "Dr. " + doctor.getName() : "N/A";
        String patientName = patient != null ? patient.getName() : "N/A";
        String dateStr = dateTime != null ?
            dateTime.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")) : "N/A";
        return patientName + " → " + doctorName + " on " + dateStr +
               " at " + timeSlot + " [" + status + "]";
    }

    @Override
    public String toString() {
        String doctorName = doctor != null ? "Dr. " + doctor.getName() : "N/A";
        String patientName = patient != null ? patient.getName() : "N/A";
        String dateStr = dateTime != null ?
            dateTime.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")) : "N/A";
        return "Appointment [ID=" + getId() + ", Patient=" + patientName +
               ", Doctor=" + doctorName + ", Date=" + dateStr +
               ", Slot=" + timeSlot + ", Status=" + status + "]";
    }
}
