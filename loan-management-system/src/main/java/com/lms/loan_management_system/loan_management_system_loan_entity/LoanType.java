package com.lms.loan_management_system.loan_management_system_loan_entity;

/**
 * Supported loan product categories.
 */

public enum LoanType {
	 /** Unsecured personal loan — typically higher interest rate. */
    PERSONAL,

    /** Secured home / mortgage loan — lower interest rate, longer tenure. */
    HOME,

    /** Secured vehicle loan — medium interest rate and tenure. */
    CAR
}
