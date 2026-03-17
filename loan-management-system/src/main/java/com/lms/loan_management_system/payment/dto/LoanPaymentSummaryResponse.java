package com.lms.loan_management_system.payment.dto;

import lombok.*;

import java.math.BigDecimal;
 
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanPaymentSummaryResponse {
 
    private String loanNumber;
    private BigDecimal principalAmount;
    private BigDecimal totalPayable;
    private BigDecimal totalPaid;
    private BigDecimal totalOutstanding;
    private BigDecimal totalInterestPaid;
    private BigDecimal totalPrincipalPaid;
    private Integer totalInstallmentsPaid;
    private Integer totalInstallments;
    private Integer remainingInstallments;
}
 