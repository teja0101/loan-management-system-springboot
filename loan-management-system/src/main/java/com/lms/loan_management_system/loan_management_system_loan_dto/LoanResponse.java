package com.lms.loan_management_system.loan_management_system_loan_dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

import com.lms.loan_management_system.loan_management_system_loan_entity.LoanStatus;
import com.lms.loan_management_system.loan_management_system_loan_entity.LoanType;


 
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanResponse {
 
    private Long id;
    private String loanNumber;
 
    // Applicant summary (no full User entity)
    private Long applicantId;
    private String applicantName;
    private String applicantEmail;
 
    private LoanType loanType;
    private LoanStatus status;
 
    private BigDecimal principalAmount;
    private BigDecimal annualInterestRate;
    private Integer tenureMonths;
 
    private BigDecimal emiAmount;
    private BigDecimal totalInterest;
    private BigDecimal totalPayable;
    private BigDecimal outstandingBalance;
 
    private String purpose;
    private String rejectionReason;
    private String approvalRemarks;
 
    private String reviewedByName;
    private LocalDateTime reviewedAt;
 
    private LocalDate disbursementDate;
    private LocalDate maturityDate;
 
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
 