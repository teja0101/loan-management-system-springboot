package com.lms.loan_management_system.loan_management_system_loan_service;

import com.lms.loan_management_system.loan_management_system_loan_dto.AmortizationScheduleResponse;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanApplicationRequest;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanApprovalRequest;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanResponse;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
 
public interface LoanService {
 
    /** CUSTOMER — submit a new loan application. */
    LoanResponse applyForLoan(Long applicantId, LoanApplicationRequest request);
 
    /** CUSTOMER — view own loan by ID. */
    LoanResponse getMyLoan(Long loanId, Long applicantId);
 
    /** CUSTOMER — paginated list of own loans. */
    Page<LoanSummaryResponse> getMyLoans(Long applicantId, Pageable pageable);
 
    /** ADMIN — get any loan by ID with full detail. */
    LoanResponse getLoanById(Long loanId);
 
    /** ADMIN — paginated search across all loans. */
    Page<LoanSummaryResponse> searchLoans(
            String status, String loanType, String keyword, Pageable pageable);
 
    /** ADMIN — approve or reject a PENDING loan. */
    LoanResponse reviewLoan(Long loanId, Long reviewerId, LoanApprovalRequest request);
 
    /** ADMIN — force-close an APPROVED loan. */
    LoanResponse closeLoan(Long loanId, Long adminId);
 
    /** Any authenticated user — get full amortization schedule for a loan. */
    AmortizationScheduleResponse getAmortizationSchedule(Long loanId, Long requesterId, boolean isAdmin);
}
 