package com.lms.loan_management_system.payment.service
;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.lms.loan_management_system.payment.dto.*;


 
public interface PaymentService {
 
    /** CUSTOMER — make an EMI payment against an approved loan. */
    PaymentResponse makePayment(Long payerId, PaymentRequest request);
 
    /** CUSTOMER — get own payment by ID. */
    PaymentResponse getMyPaymentById(Long paymentId, Long payerId);
 
    /** CUSTOMER — paginated list of own payments. */
    Page<PaymentSummaryResponse> getMyPayments(Long payerId, Pageable pageable);
 
    /** CUSTOMER / ADMIN — get all payments for a specific loan. */
    Page<PaymentSummaryResponse> getPaymentsByLoanId(Long loanId, Long requesterId, boolean isAdmin, Pageable pageable);
 
    /** CUSTOMER / ADMIN — get payment summary stats for a loan. */
    LoanPaymentSummaryResponse getLoanPaymentSummary(Long loanId, Long requesterId, boolean isAdmin);
 
    /** ADMIN — get any payment by ID. */
    PaymentResponse getPaymentById(Long paymentId);
 
    /** ADMIN — search all payments with filters. */
    Page<PaymentSummaryResponse> searchPayments(String status, String keyword, Pageable pageable);
}
 