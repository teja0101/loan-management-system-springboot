package com.lms.loan_management_system.loan_management_system_loan_entity;

/**
 * Lifecycle states of a loan application.
 */

public enum LoanStatus {

    /** Submitted by customer, awaiting officer/admin review. */
    PENDING,

    /** Approved by admin — disbursement in progress or active. */
    APPROVED,

    /** Rejected by admin — no further action. */
    REJECTED,

    /** Fully repaid or manually closed by admin. */
    CLOSED
}
