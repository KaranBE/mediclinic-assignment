package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.util.DataStore;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for billing operations.
 * Uses BillFactory for bill creation and demonstrates dynamic dispatch via
 * Payable.
 */
public class BillingService {

    private final DataStore<Bill> billStore;

    public BillingService(DataStore<Bill> billStore) {
        this.billStore = billStore;
    }

    /**
     * Generate a bill using the Factory pattern.
     * 
     * @param appointment the appointment to generate a bill for
     * @param billType    "CONSULTATION", "PROCEDURE", or "FOLLOWUP"
     * @return the created Bill
     */
    public Bill generateBill(Appointment appointment, String billType) {
        Bill bill = BillFactory.createBill(appointment, billType);
        billStore.add(bill.getId(), bill);

        // Demonstrate dynamic dispatch — calling generateBill() via Payable reference
        Payable payable = bill;
        System.out.println(payable.generateBill());

        return bill;
    }

    /**
     * Get a BillSummary (immutable) for a given bill ID.
     */
    public BillSummary getBillSummary(String billId) {
        Bill bill = billStore.getById(billId);
        if (bill == null) {
            System.out.println("❌ Bill not found: " + billId);
            return null;
        }
        return BillSummary.fromBill(bill);
    }

    /**
     * Get all bills.
     */
    public List<Bill> getAllBills() {
        return billStore.getAll();
    }

    /**
     * Get all bill summaries (immutable).
     */
    public List<BillSummary> getAllBillSummaries() {
        return billStore.getAll().stream()
                .map(BillSummary::fromBill)
                .collect(Collectors.toList());
    }

    /**
     * Get bills for a specific patient.
     */
    public List<Bill> getBillsByPatient(String patientId) {
        return billStore.getAll().stream()
                .filter(b -> b.getAppointment() != null &&
                        b.getAppointment().getPatient() != null &&
                        b.getAppointment().getPatient().getId().equals(patientId))
                .collect(Collectors.toList());
    }

    /**
     * Calculate total revenue from all bills.
     */
    public double getTotalRevenue() {
        return billStore.getAll().stream()
                .mapToDouble(Bill::getTotalAmount)
                .sum();
    }

    // ====== STORE ACCESS ======

    public DataStore<Bill> getStore() {
        return billStore;
    }
}
