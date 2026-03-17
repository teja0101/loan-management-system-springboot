package com.lms.loan_management_system.payment;



import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.User;
import com.lms.loan_management_system.loan_management_system_common_exception.ApiResponse;
import com.lms.loan_management_system.payment.dto.*;
import com.lms.loan_management_system.payment.service.PaymentService;
 
@Slf4j
@RestController
@RequestMapping("/payments")
public class PaymentController {
 
    private final PaymentService paymentService;
 
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
        log.info("PaymentController Loaded ✅");
    }
 
    // =========================================================================
    //  CUSTOMER ENDPOINTS
    // =========================================================================
 
    /**
     * POST /api/payments
     * Submit an EMI payment for an approved loan.
     * Access: ROLE_CUSTOMER
     */
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> makePayment(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody PaymentRequest request) {
 
        PaymentResponse response = paymentService.makePayment(currentUser.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Payment processed successfully", response));
    }
    
    
    // cheking
    @GetMapping("/test")
    public String Home (){
    	
    	
    	return "this test for payment";
    }
 
    /**
     * GET /api/payments/my
     * Get paginated list of own payments.
     * Access: ROLE_CUSTOMER
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Page<PaymentSummaryResponse>>> getMyPayments(
            @AuthenticationPrincipal User currentUser,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
 
        Page<PaymentSummaryResponse> payments =
                paymentService.getMyPayments(currentUser.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.ok(payments));
    }
 
    /**
     * GET /api/payments/my/{paymentId}
     * Get full detail of a specific own payment.
     * Access: ROLE_CUSTOMER
     */
    @GetMapping("/my/{paymentId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> getMyPaymentById(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long paymentId) {
 
        PaymentResponse response =
                paymentService.getMyPaymentById(paymentId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
 
    /**
     * GET /api/payments/my/loan/{loanId}
     * Get all payments made by the customer for a specific loan.
     * Access: ROLE_CUSTOMER
     */
    @GetMapping("/my/loan/{loanId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Page<PaymentSummaryResponse>>> getMyLoanPayments(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long loanId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
 
        Page<PaymentSummaryResponse> payments =
                paymentService.getPaymentsByLoanId(loanId, currentUser.getId(), false, pageable);
        return ResponseEntity.ok(ApiResponse.ok(payments));
    }
 
    /**
     * GET /api/payments/my/loan/{loanId}/summary
     * Get payment stats for a specific loan owned by the customer.
     * Access: ROLE_CUSTOMER
     */
    @GetMapping("/my/loan/{loanId}/summary")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<LoanPaymentSummaryResponse>> getMyLoanPaymentSummary(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long loanId) {
 
        LoanPaymentSummaryResponse summary =
                paymentService.getLoanPaymentSummary(loanId, currentUser.getId(), false);
        return ResponseEntity.ok(ApiResponse.ok(summary));
    }
 
    // =========================================================================
    //  ADMIN ENDPOINTS
    // =========================================================================
 
    /**
     * GET /api/payments
     * Search all payments with optional filters.
     * Access: ROLE_ADMIN | ROLE_OFFICER
     *
     * @param status  optional filter by PaymentStatus name
     * @param keyword optional search by loan number / payment reference / payer email
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<ApiResponse<Page<PaymentSummaryResponse>>> searchPayments(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
 
        Page<PaymentSummaryResponse> payments =
                paymentService.searchPayments(status, keyword, pageable);
        return ResponseEntity.ok(ApiResponse.ok(payments));
    }
 
    /**
     * GET /api/payments/{paymentId}
     * Get full payment detail by ID.
     * Access: ROLE_ADMIN | ROLE_OFFICER
     */
    @GetMapping("/{paymentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            @PathVariable Long paymentId) {
 
        PaymentResponse response = paymentService.getPaymentById(paymentId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
 
    /**
     * GET /api/payments/loan/{loanId}
     * Get all payments for any loan.
     * Access: ROLE_ADMIN | ROLE_OFFICER
     */
    @GetMapping("/loan/{loanId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<ApiResponse<Page<PaymentSummaryResponse>>> getLoanPayments(
            @AuthenticationPrincipal User currentAdmin,
            @PathVariable Long loanId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
 
        Page<PaymentSummaryResponse> payments =
                paymentService.getPaymentsByLoanId(loanId, currentAdmin.getId(), true, pageable);
        return ResponseEntity.ok(ApiResponse.ok(payments));
    }
 
    /**
     * GET /api/payments/loan/{loanId}/summary
     * Get payment summary stats for any loan.
     * Access: ROLE_ADMIN | ROLE_OFFICER
     */
    @GetMapping("/loan/{loanId}/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<ApiResponse<LoanPaymentSummaryResponse>> getLoanPaymentSummary(
            @AuthenticationPrincipal User currentAdmin,
            @PathVariable Long loanId) {
 
        LoanPaymentSummaryResponse summary =
                paymentService.getLoanPaymentSummary(loanId, currentAdmin.getId(), true);
        return ResponseEntity.ok(ApiResponse.ok(summary));
    }
}
 
