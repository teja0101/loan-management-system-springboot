package com.lms.loan_management_system.loan_management_system_loan;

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
import com.lms.loan_management_system.loan_management_system_loan_dto.AmortizationScheduleResponse;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanApplicationRequest;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanApprovalRequest;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanResponse;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanSummaryResponse;
import com.lms.loan_management_system.loan_management_system_loan_service.LoanService;
import com.lms.loan_management_system.loan_management_system_loan_service.LoanServiceImpl;
 

@Slf4j
@RestController
@RequestMapping("/loans")
public class LoanController {
 
    private final LoanService loanService;
 
    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }
 
    // =========================================================================
    //  CUSTOMER ENDPOINTS
    // =========================================================================
 
    /**
     * POST /api/loans
     * Submit a new loan application.
     * Access: ROLE_CUSTOMER
     */
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<LoanResponse>> applyForLoan(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody LoanApplicationRequest request) {
 
        LoanResponse response = loanService.applyForLoan(currentUser.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Loan application submitted successfully", response));
    }
 
    /**
     * GET /api/loans/my
     * Get paginated list of the authenticated customer's own loans.
     * Access: ROLE_CUSTOMER
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Page<LoanSummaryResponse>>> getMyLoans(
            @AuthenticationPrincipal User currentUser,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
 
        Page<LoanSummaryResponse> loans = loanService.getMyLoans(currentUser.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.ok(loans));
    }
 
    /**
     * GET /api/loans/my/{loanId}
     * Get full detail of a specific loan belonging to the authenticated customer.
     * Access: ROLE_CUSTOMER
     */
    @GetMapping("/my/{loanId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<LoanResponse>> getMyLoanById(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long loanId) {
 
        LoanResponse response = loanService.getMyLoan(loanId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
 
    /**
     * GET /api/loans/my/{loanId}/schedule
     * Get amortization schedule for customer's own approved loan.
     * Access: ROLE_CUSTOMER
     */
    @GetMapping("/my/{loanId}/schedule")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<AmortizationScheduleResponse>> getMyLoanSchedule(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long loanId) {
 
        AmortizationScheduleResponse schedule =
                loanService.getAmortizationSchedule(loanId, currentUser.getId(), false);
        return ResponseEntity.ok(ApiResponse.ok(schedule));
    }
 
    // =========================================================================
    //  ADMIN ENDPOINTS
    // =========================================================================
 
    /**
     * GET /api/loans
     * Search and filter all loans in the system.
     * Access: ROLE_ADMIN or ROLE_OFFICER
     *
     * @param status   optional filter by LoanStatus name
     * @param loanType optional filter by LoanType name
     * @param keyword  optional search term (applicant name / email / loan number)
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<ApiResponse<Page<LoanSummaryResponse>>> searchLoans(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String loanType,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
 
        Page<LoanSummaryResponse> loans =
                loanService.searchLoans(status, loanType, keyword, pageable);
        return ResponseEntity.ok(ApiResponse.ok(loans));
    }
 
    /**
     * GET /api/loans/{loanId}
     * Get full loan detail by ID.
     * Access: ROLE_ADMIN or ROLE_OFFICER
     */
    @GetMapping("/{loanId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<ApiResponse<LoanResponse>> getLoanById(
            @PathVariable Long loanId) {
 
        LoanResponse response = loanService.getLoanById(loanId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
 
    /**
     * PUT /api/loans/{loanId}/review
     * Approve or reject a PENDING loan application.
     * Access: ROLE_ADMIN only
     */
    @PutMapping("/{loanId}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LoanResponse>> reviewLoan(
            @AuthenticationPrincipal User currentAdmin,
            @PathVariable Long loanId,
            @Valid @RequestBody LoanApprovalRequest request) {
 
        LoanResponse response = loanService.reviewLoan(loanId, currentAdmin.getId(), request);
 
        String message = Boolean.TRUE.equals(request.getApproved())
                ? "Loan approved successfully"
                : "Loan rejected successfully";
 
        return ResponseEntity.ok(ApiResponse.ok(message, response));
    }
 
    /**
     * PUT /api/loans/{loanId}/close
     * Force-close an APPROVED loan (e.g. early settlement or administrative closure).
     * Access: ROLE_ADMIN only
     */
    @PutMapping("/{loanId}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LoanResponse>> closeLoan(
            @AuthenticationPrincipal User currentAdmin,
            @PathVariable Long loanId) {
 
        LoanResponse response = loanService.closeLoan(loanId, currentAdmin.getId());
        return ResponseEntity.ok(ApiResponse.ok("Loan closed successfully", response));
    }
 
    /**
     * GET /api/loans/{loanId}/schedule
     * Get full amortization schedule for any loan.
     * Access: ROLE_ADMIN or ROLE_OFFICER
     */
    @GetMapping("/{loanId}/schedule")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<ApiResponse<AmortizationScheduleResponse>> getLoanSchedule(
            @AuthenticationPrincipal User currentAdmin,
            @PathVariable Long loanId) {
 
        AmortizationScheduleResponse schedule =
                loanService.getAmortizationSchedule(loanId, currentAdmin.getId(), true);
        return ResponseEntity.ok(ApiResponse.ok(schedule));
    }
}
 