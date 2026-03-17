package com.lms.loan_management_system.payment.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lms.loan_management_system.payment.entity.Payment;
import com.lms.loan_management_system.payment.entity.PaymentMode;
import com.lms.loan_management_system.payment.entity.PaymentStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
 
    /** Find by unique human-readable payment reference. */
    Optional<Payment> findByPaymentReference(String paymentReference);
 
    /** All payments for a specific loan (paginated). */
    Page<Payment> findByLoanId(Long loanId, Pageable pageable);
 
    /** All payments made by a specific customer (paginated). */
    Page<Payment> findByPayerId(Long payerId, Pageable pageable);
 
    /** All payments for a loan filtered by status. */
    Page<Payment> findByLoanIdAndStatus(Long loanId, PaymentStatus status, Pageable pageable);
 
    /** All payments made by a customer filtered by status. */
    Page<Payment> findByPayerIdAndStatus(Long payerId, PaymentStatus status, Pageable pageable);
 
    /** Count successful payments for a loan — used to track installment number. */
    long countByLoanIdAndStatus(Long loanId, PaymentStatus status);
 
    /** Sum of all successfully paid amounts for a loan. */
    @Query("""
            SELECT COALESCE(SUM(p.amountPaid), 0)
            FROM Payment p
            WHERE p.loan.id = :loanId
              AND p.status  = 'SUCCESS'
            """)
    BigDecimal sumSuccessfulPaymentsByLoanId(@Param("loanId") Long loanId);
 
    /** Full payment detail with loan and payer — avoids N+1. */
    @Query("""
            SELECT p FROM Payment p
            JOIN FETCH p.loan l
            JOIN FETCH p.payer u
            WHERE p.id = :id
            """)
    Optional<Payment> findByIdWithDetails(@Param("id") Long id);
 
    /** All SUCCESS payments for a loan ordered by installment number — used for ledger. */
    @Query("""
            SELECT p FROM Payment p
            WHERE p.loan.id = :loanId
              AND p.status  = com.lms.loan_management_system.payment.entity.PaymentStatus.SUCCESS
            ORDER BY p.installmentNumber ASC
            """)
    List<Payment> findSuccessfulPaymentsByLoanIdOrdered(@Param("loanId") Long loanId);
 
    /** Admin search — filter by loan reference, payer email, or payment reference. */
    @Query("""
            SELECT p FROM Payment p
            JOIN FETCH p.loan l
            JOIN FETCH p.payer u
            WHERE (:status  IS NULL OR p.status = :status)
              AND (:keyword  IS NULL
                   OR LOWER(l.loanNumber)        LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.paymentReference)  LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.email)              LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Payment> searchPayments(
            @Param("status")  PaymentStatus status,
            @Param("keyword") String keyword,
            Pageable pageable);
}
 