package com.lms.loan_management_system.payment.entity;

import jakarta.persistence.*;
import lombok.*;
 
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.User;
import com.lms.loan_management_system.loan_management_system_common_entity.BaseEntity;
import com.lms.loan_management_system.loan_management_system_loan_entity.Loan;
 
@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_payments_loan_id",        columnList = "loan_id"),
        @Index(name = "idx_payments_payer_id",        columnList = "payer_id"),
        @Index(name = "idx_payments_status",          columnList = "status"),
        @Index(name = "idx_payments_reference",       columnList = "payment_reference", unique = true),
        @Index(name = "idx_payments_loan_status",     columnList = "loan_id, status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment extends BaseEntity {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    /** Unique human-readable payment reference e.g. PAY-2024-00000001 */
    @Column(name = "payment_reference", nullable = false, unique = true, length = 30)
    private String paymentReference;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_id", nullable = false)
    private User payer;
 
    /** Total amount paid in this transaction. */
    @Column(name = "amount_paid", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountPaid;
 
    /** Principal component applied from this payment. */
    @Column(name = "principal_component", precision = 15, scale = 2)
    private BigDecimal principalComponent;
 
    /** Interest component applied from this payment. */
    @Column(name = "interest_component", precision = 15, scale = 2)
    private BigDecimal interestComponent;
 
    /** Outstanding loan balance after this payment is applied. */
    @Column(name = "outstanding_balance_after", precision = 15, scale = 2)
    private BigDecimal outstandingBalanceAfter;
 
    /** EMI installment number this payment covers (1-based). */
    @Column(name = "installment_number")
    private Integer installmentNumber;
 
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_mode", nullable = false, length = 20)
    private PaymentMode paymentMode;
 
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;
 
    /** External transaction / UTR reference from payment gateway or bank. */
    @Column(name = "transaction_reference", length = 100)
    private String transactionReference;
 
    /** Failure reason populated when status = FAILED. */
    @Column(name = "failure_reason", length = 500)
    private String failureReason;
 
    /** Remarks entered by customer or admin. */
    @Column(name = "remarks", length = 500)
    private String remarks;
 
    /** Timestamp when payment was confirmed/processed. */
    @Column(name = "paid_at")
    private LocalDateTime paidAt;
}
 