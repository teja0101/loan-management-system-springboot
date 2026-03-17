package com.lms.loan_management_system.loan_management_system_loan_entity;

import java.math.BigDecimal;
import jakarta.persistence.Index;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.User;
import com.lms.loan_management_system.loan_management_system_common_entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "loans", indexes = {
        @Index(name = "idx_loans_user_id",      columnList = "user_id"),
        @Index(name = "idx_loans_status",        columnList = "status"),
        @Index(name = "idx_loans_loan_number",   columnList = "loan_number", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Loan extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-readable unique reference, e.g. LN-2024-000001 */
    @Column(name = "loan_number", nullable = false, unique = true, length = 30)
    private String loanNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User applicant;

    @Enumerated(EnumType.STRING)
    @Column(name = "loan_type", nullable = false, length = 20)
    private LoanType loanType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private LoanStatus status = LoanStatus.PENDING;

    /** Principal amount requested by the customer. */
    @Column(name = "principal_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal principalAmount;

    /** Annual interest rate as a percentage, e.g. 10.5 means 10.5% per annum. */
    @Column(name = "annual_interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal annualInterestRate;

    /** Repayment tenure in months. */
    @Column(name = "tenure_months", nullable = false)
    private Integer tenureMonths;

    /**
     * Monthly EMI computed via reducing balance formula on approval.
     * Stored so it never drifts if rate config changes later.
     */
    @Column(name = "emi_amount", precision = 15, scale = 2)
    private BigDecimal emiAmount;

    /** Total interest payable over the full tenure. */
    @Column(name = "total_interest", precision = 15, scale = 2)
    private BigDecimal totalInterest;

    /** Total repayment = principal + total interest. */
    @Column(name = "total_payable", precision = 15, scale = 2)
    private BigDecimal totalPayable;

    /** Remaining principal outstanding — decremented on each payment. */
    @Column(name = "outstanding_balance", precision = 15, scale = 2)
    private BigDecimal outstandingBalance;

    /** Free-text reason provided by the customer at application time. */
    @Column(name = "purpose", length = 500)
    private String purpose;

    /** Rejection reason populated by admin on rejection. */
    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    /** Admin remarks on approval. */
    @Column(name = "approval_remarks", length = 500)
    private String approvalRemarks;

    /** User who approved or rejected — nullable until actioned. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    /** Date from which EMI schedule starts (set on approval). */
    @Column(name = "disbursement_date")
    private LocalDate disbursementDate;

    /** Expected closure date = disbursement + tenure months. */
    @Column(name = "maturity_date")
    private LocalDate maturityDate;

	
}
