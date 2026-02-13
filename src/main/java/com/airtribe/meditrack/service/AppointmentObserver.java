package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;

/**
 * Observer interface for appointment status changes.
 * Demonstrates the Observer design pattern.
 */
public interface AppointmentObserver {

    /**
     * Called when an appointment status changes.
     * 
     * @param appointment the appointment that changed
     * @param message     a human-readable message about the change
     */
    void onAppointmentUpdate(Appointment appointment, String message);
}
