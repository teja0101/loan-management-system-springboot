package com.lms.loan_management_system.payment.entity;

/**
 * Lifecycle states of a payment transaction.
 */
public enum PaymentStatus {
 
    /** Payment initiated but not yet confirmed. */
    PENDING,
 
    /** Payment successfully processed and applied to loan. */
    SUCCESS,
 
    /** Payment processing failed — outstanding balance unchanged. */
    FAILED
}