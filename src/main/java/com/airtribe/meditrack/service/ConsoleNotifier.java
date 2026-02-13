package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;

/**
 * Console-based implementation of AppointmentObserver.
 * Prints notification messages to the console.
 */
public class ConsoleNotifier implements AppointmentObserver {

    @Override
    public void onAppointmentUpdate(Appointment appointment, String message) {
        String patientName = appointment.getPatient() != null ? appointment.getPatient().getName() : "Unknown";
        String doctorName = appointment.getDoctor() != null ? "Dr. " + appointment.getDoctor().getName() : "Unknown";

        System.out.println("\n🔔 ═══════════════════════════════════════════");
        System.out.println("   APPOINTMENT NOTIFICATION");
        System.out.println("   " + message);
        System.out.println("   Patient: " + patientName);
        System.out.println("   Doctor : " + doctorName);
        System.out.println("   Status : " + appointment.getStatus());
        System.out.println("   Appt ID: " + appointment.getId());
        System.out.println("🔔 ═══════════════════════════════════════════\n");
    }
}
