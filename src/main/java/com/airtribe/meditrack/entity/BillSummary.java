package com.airtribe.meditrack.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable class representing a bill summary.
 * - All fields are final
 * - No setters
 * - Only constructor-based initialization
 * - Thread-safe by design
 */
public final class BillSummary {

    private final String billId;
    private final String patientName;
    private final String doctorName;
    private final double totalAmount;
    private final LocalDateTime date;

    /**
     * Constructor — only way to set fields (immutable).
     */
    public BillSummary(String billId, String patientName, String doctorName,
                       double totalAmount, LocalDateTime date) {
        this.billId = billId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.totalAmount = totalAmount;
        this.date = date;
    }

    /**
     * Factory method to create from a Bill object.
     */
    public static BillSummary fromBill(Bill bill) {
        String patientName = "N/A";
        String doctorName = "N/A";
        if (bill.getAppointment() != null) {
            if (bill.getAppointment().getPatient() != null) {
                patientName = bill.getAppointment().getPatient().getName();
            }
            if (bill.getAppointment().getDoctor() != null) {
                doctorName = "Dr. " + bill.getAppointment().getDoctor().getName();
            }
        }
        return new BillSummary(
            bill.getId(), patientName, doctorName,
            bill.getTotalAmount(), bill.getCreatedAt()
        );
    }

    // --- Only Getters, NO Setters (immutable) ---
    public String getBillId() {
        return billId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    @Override
    public String toString() {
        String dateStr = date != null ?
            date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")) : "N/A";
        return "BillSummary [ID=" + billId + ", Patient=" + patientName +
               ", Doctor=" + doctorName +
               ", Total=₹" + String.format("%.2f", totalAmount) +
               ", Date=" + dateStr + "]";
    }
}
