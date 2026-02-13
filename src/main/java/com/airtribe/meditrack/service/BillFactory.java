package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.util.IdGenerator;

/**
 * Factory for creating different types of Bill objects.
 * Demonstrates the Factory design pattern.
 */
public class BillFactory {

    /**
     * Create a bill for a given appointment and type.
     * 
     * @param appointment the appointment to bill for
     * @param type        the bill type — "CONSULTATION", "PROCEDURE", or "FOLLOWUP"
     * @return a new Bill instance with the correct amount calculated
     */
    public static Bill createBill(Appointment appointment, String type) {
        String id = IdGenerator.getInstance().generateBillId();
        return new Bill(id, appointment, type);
    }

    /**
     * Create a default consultation bill.
     */
    public static Bill createConsultationBill(Appointment appointment) {
        return createBill(appointment, "CONSULTATION");
    }

    /**
     * Create a procedure bill (2.5x the consultation fee).
     */
    public static Bill createProcedureBill(Appointment appointment) {
        return createBill(appointment, "PROCEDURE");
    }

    /**
     * Create a follow-up bill (0.5x the consultation fee).
     */
    public static Bill createFollowUpBill(Appointment appointment) {
        return createBill(appointment, "FOLLOWUP");
    }
}
