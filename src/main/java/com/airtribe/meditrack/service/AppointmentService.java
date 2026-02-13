package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service class for Appointment management.
 * Demonstrates:
 * - Observer pattern: notifies registered listeners on appointment changes
 * - Streams: appointments per doctor analytics
 */
public class AppointmentService {

    private final DataStore<Appointment> appointmentStore;
    private final List<AppointmentObserver> observers;

    public AppointmentService(DataStore<Appointment> appointmentStore) {
        this.appointmentStore = appointmentStore;
        this.observers = new ArrayList<>();
    }

    // ====== OBSERVER PATTERN ======

    public void addObserver(AppointmentObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(AppointmentObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(Appointment appointment, String message) {
        for (AppointmentObserver observer : observers) {
            observer.onAppointmentUpdate(appointment, message);
        }
    }

    // ====== APPOINTMENT MANAGEMENT ======

    /**
     * Create a new appointment.
     */
    public Appointment createAppointment(Doctor doctor, Patient patient,
            LocalDateTime dateTime, String timeSlot) {
        Validator.validateNotNull(doctor, "Doctor");
        Validator.validateNotNull(patient, "Patient");
        Validator.validateNotNull(dateTime, "Date/Time");

        // Check if slot is available
        if (!doctor.getAvailableSlots().contains(timeSlot)) {
            System.out.println("❌ Time slot " + timeSlot + " is not available for Dr. " + doctor.getName());
            return null;
        }

        String id = IdGenerator.getInstance().generateAppointmentId();
        Appointment appointment = new Appointment(id, doctor, patient, dateTime, timeSlot);

        // Remove slot from doctor's availability
        doctor.removeSlot(timeSlot);

        appointmentStore.add(id, appointment);
        notifyObservers(appointment, "New appointment booked!");
        System.out.println("✅ Appointment created: " + appointment.getSummary());
        return appointment;
    }

    /**
     * Get an appointment by ID.
     */
    public Appointment getAppointment(String id) throws AppointmentNotFoundException {
        Appointment apt = appointmentStore.getById(id);
        if (apt == null) {
            throw new AppointmentNotFoundException("Appointment not found: " + id);
        }
        return apt;
    }

    /**
     * Get all appointments.
     */
    public List<Appointment> getAllAppointments() {
        return appointmentStore.getAll();
    }

    /**
     * Cancel an appointment.
     */
    public boolean cancelAppointment(String id) throws AppointmentNotFoundException {
        Appointment apt = getAppointment(id);
        if (apt.getStatus() == AppointmentStatus.CANCELLED) {
            System.out.println("⚠ Appointment already cancelled: " + id);
            return false;
        }
        apt.setStatus(AppointmentStatus.CANCELLED);

        // Restore the time slot to the doctor
        if (apt.getDoctor() != null && apt.getTimeSlot() != null) {
            apt.getDoctor().addSlot(apt.getTimeSlot());
        }

        notifyObservers(apt, "Appointment cancelled.");
        System.out.println("✅ Appointment cancelled: " + id);
        return true;
    }

    /**
     * Get appointments for a specific doctor.
     */
    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        return appointmentStore.getAll().stream()
                .filter(a -> a.getDoctor() != null && a.getDoctor().getId().equals(doctorId))
                .collect(Collectors.toList());
    }

    /**
     * Get appointments for a specific patient.
     */
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return appointmentStore.getAll().stream()
                .filter(a -> a.getPatient() != null && a.getPatient().getId().equals(patientId))
                .collect(Collectors.toList());
    }

    // ====== STREAMS & ANALYTICS ======

    /**
     * Count appointments per doctor (uses streams).
     */
    public Map<String, Long> getAppointmentsPerDoctor() {
        return appointmentStore.getAll().stream()
                .filter(a -> a.getDoctor() != null)
                .collect(Collectors.groupingBy(
                        a -> "Dr. " + a.getDoctor().getName(),
                        Collectors.counting()));
    }

    /**
     * Get count of appointments by status.
     */
    public Map<AppointmentStatus, Long> getAppointmentsByStatus() {
        return appointmentStore.getAll().stream()
                .collect(Collectors.groupingBy(
                        Appointment::getStatus,
                        Collectors.counting()));
    }

    // ====== STORE ACCESS ======

    public DataStore<Appointment> getStore() {
        return appointmentStore;
    }
}
