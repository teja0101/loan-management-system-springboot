package com.lms.loan_management_system.payment.entity;


/**
 * Supported payment modes.
 */
public enum PaymentMode {
 
    /** Online bank transfer / NEFT / RTGS. */
    BANK_TRANSFER,
 
    /** UPI payment (GPay, PhonePe, Paytm, etc.). */
    UPI,
 
    /** Credit or debit card payment. */
    CARD,
 
    /** Physical cash payment at branch. */
    CASH,
 
    /** Auto-debit / standing instruction / NACH mandate. */
    AUTO_DEBIT
}
