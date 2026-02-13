package com.airtribe.meditrack.constants;

/**
 * Application-wide constants.
 * Demonstrates static block for initialization.
 */
public final class Constants {

    // Tax rate applied to bills (18% GST)
    public static final double TAX_RATE = 0.18;

    // File paths for CSV persistence
    public static final String DATA_DIR = "data/";
    public static final String PATIENTS_FILE = DATA_DIR + "patients.csv";
    public static final String DOCTORS_FILE = DATA_DIR + "doctors.csv";
    public static final String APPOINTMENTS_FILE = DATA_DIR + "appointments.csv";
    public static final String BILLS_FILE = DATA_DIR + "bills.csv";

    // Application config
    public static final String APP_NAME = "MediTrack";
    public static final String APP_VERSION = "1.0.0";

    // Static block — demonstrates static initialization
    static {
        System.out.println("==============================================");
        System.out.println("  " + APP_NAME + " v" + APP_VERSION + " — Initializing...");
        System.out.println("  Tax Rate: " + (TAX_RATE * 100) + "%");
        System.out.println("==============================================");
    }

    // Private constructor prevents instantiation
    private Constants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated.");
    }
}
