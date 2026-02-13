package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.constants.Constants;

/**
 * Bill entity - implements Payable interface.
 * Demonstrates:
 *  - Polymorphism: overridden generateBill() and dynamic dispatch
 *  - Interface implementation with default method usage (applyTax)
 */
public class Bill extends MedicalEntity implements Payable {

    private Appointment appointment;
    private double amount;
    private double taxAmount;
    private double totalAmount;
    private String billType; // "CONSULTATION", "PROCEDURE", "FOLLOWUP"

    // Default constructor
    public Bill() {
        super();
    }

    // Full constructor
    public Bill(String id, Appointment appointment, String billType) {
        super(id);
        this.appointment = appointment;
        this.billType = billType;
        this.amount = calculateBaseAmount();
        this.taxAmount = this.amount * Constants.TAX_RATE;
        this.totalAmount = applyTax(this.amount); // uses Payable default method
    }

    /**
     * Calculate base amount depending on bill type.
     * Demonstrates strategy-like behavior based on billType.
     */
    private double calculateBaseAmount() {
        if (appointment == null || appointment.getDoctor() == null) return 0;
        double baseFee = appointment.getDoctor().getConsultationFee();
        return switch (billType) {
            case "CONSULTATION" -> baseFee;
            case "PROCEDURE" -> baseFee * 2.5;
            case "FOLLOWUP" -> baseFee * 0.5;
            default -> baseFee;
        };
    }

    // --- Payable interface implementation ---
    @Override
    public double calculateTotal() {
        return totalAmount;
    }

    /**
     * Generate bill — overridden for polymorphism.
     * Demonstrates dynamic dispatch when called via Payable reference.
     */
    @Override
    public String generateBill() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════╗\n");
        sb.append("║            MEDITRACK BILL                ║\n");
        sb.append("╠══════════════════════════════════════════╣\n");
        sb.append(String.format("║  Bill ID    : %-26s ║%n", getId()));
        sb.append(String.format("║  Type       : %-26s ║%n", billType));
        if (appointment != null) {
            String doctorName = appointment.getDoctor() != null ?
                "Dr. " + appointment.getDoctor().getName() : "N/A";
            String patientName = appointment.getPatient() != null ?
                appointment.getPatient().getName() : "N/A";
            sb.append(String.format("║  Patient    : %-26s ║%n", patientName));
            sb.append(String.format("║  Doctor     : %-26s ║%n", doctorName));
            sb.append(String.format("║  Appt ID    : %-26s ║%n", appointment.getId()));
        }
        sb.append("╠══════════════════════════════════════════╣\n");
        sb.append(String.format("║  Base Amount: ₹%-24.2f ║%n", amount));
        sb.append(String.format("║  Tax (%.0f%%)  : ₹%-24.2f ║%n", Constants.TAX_RATE * 100, taxAmount));
        sb.append(String.format("║  Total      : ₹%-24.2f ║%n", totalAmount));
        sb.append("╚══════════════════════════════════════════╝\n");
        return sb.toString();
    }

    // --- Getters and Setters ---
    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(double taxAmount) {
        this.taxAmount = taxAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getBillType() {
        return billType;
    }

    public void setBillType(String billType) {
        this.billType = billType;
    }

    // --- MedicalEntity abstract methods ---
    @Override
    public String getEntityType() {
        return "Bill";
    }

    @Override
    public String getSummary() {
        String patientName = (appointment != null && appointment.getPatient() != null) ?
            appointment.getPatient().getName() : "N/A";
        return "Bill for " + patientName + " — Total: ₹" + String.format("%.2f", totalAmount);
    }

    @Override
    public String toString() {
        return "Bill [ID=" + getId() + ", Type=" + billType +
               ", Amount=₹" + String.format("%.2f", amount) +
               ", Tax=₹" + String.format("%.2f", taxAmount) +
               ", Total=₹" + String.format("%.2f", totalAmount) + "]";
    }
}
