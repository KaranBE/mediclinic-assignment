package com.airtribe.meditrack.exception;

/**
 * Custom checked exception thrown when an appointment is not found.
 */
public class AppointmentNotFoundException extends Exception {

    public AppointmentNotFoundException(String message) {
        super(message);
    }

    public AppointmentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
