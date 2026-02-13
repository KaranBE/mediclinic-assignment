package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Singleton IdGenerator — generates unique prefixed IDs.
 * Demonstrates both Eager and Lazy singleton patterns.
 *
 * This implementation uses EAGER initialization (instance created at class load).
 * A lazy alternative is shown in the inner class LazyHolder.
 */
public class IdGenerator {

    // ====== EAGER SINGLETON ======
    private static final IdGenerator INSTANCE = new IdGenerator();

    private final AtomicInteger doctorCounter = new AtomicInteger(0);
    private final AtomicInteger patientCounter = new AtomicInteger(0);
    private final AtomicInteger appointmentCounter = new AtomicInteger(0);
    private final AtomicInteger billCounter = new AtomicInteger(0);

    // Static block — demonstrates static initialization
    static {
        System.out.println("[IdGenerator] Singleton initialized (eager). Ready to generate IDs.");
    }

    // Private constructor — prevents external instantiation
    private IdGenerator() {
    }

    /**
     * Get the singleton instance (eager).
     */
    public static IdGenerator getInstance() {
        return INSTANCE;
    }

    // ====== LAZY SINGLETON (Bill of Materials / Holder pattern) ======
    // Shown for educational purposes — not used in the app by default.
    private static class LazyHolder {
        private static final IdGenerator LAZY_INSTANCE = new IdGenerator();
    }

    /**
     * Get the singleton instance (lazy — initialized on first call).
     */
    public static IdGenerator getLazyInstance() {
        return LazyHolder.LAZY_INSTANCE;
    }

    // ====== ID Generation ======
    public String generateDoctorId() {
        return String.format("DOC-%03d", doctorCounter.incrementAndGet());
    }

    public String generatePatientId() {
        return String.format("PAT-%03d", patientCounter.incrementAndGet());
    }

    public String generateAppointmentId() {
        return String.format("APT-%03d", appointmentCounter.incrementAndGet());
    }

    public String generateBillId() {
        return String.format("BIL-%03d", billCounter.incrementAndGet());
    }

    // ====== Counter management for CSV loading ======
    public void setDoctorCounter(int value) {
        doctorCounter.set(value);
    }

    public void setPatientCounter(int value) {
        patientCounter.set(value);
    }

    public void setAppointmentCounter(int value) {
        appointmentCounter.set(value);
    }

    public void setBillCounter(int value) {
        billCounter.set(value);
    }
}
