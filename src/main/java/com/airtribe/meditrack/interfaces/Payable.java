package com.airtribe.meditrack.interfaces;

import com.airtribe.meditrack.constants.Constants;

/**
 * Interface for entities that support billing/payment.
 * Demonstrates interface with default method for tax calculation.
 */
public interface Payable {

    /**
     * Calculate the total amount (before tax).
     * @return the base amount
     */
    double calculateTotal();

    /**
     * Generate a bill string representation.
     * @return formatted bill string
     */
    String generateBill();

    /**
     * Default method to apply tax on a given amount.
     * @param amount the pre-tax amount
     * @return the amount after applying tax
     */
    default double applyTax(double amount) {
        return amount + (amount * Constants.TAX_RATE);
    }
}
