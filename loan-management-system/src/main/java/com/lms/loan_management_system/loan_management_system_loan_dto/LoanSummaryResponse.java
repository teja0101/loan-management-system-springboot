package com.lms.loan_management_system.loan_management_system_loan_dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

import com.lms.loan_management_system.loan_management_system_loan_entity.LoanStatus;
import com.lms.loan_management_system.loan_management_system_loan_entity.LoanType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanSummaryResponse {

   private Long id;
   private String loanNumber;
   private String applicantName;
   private LoanType loanType;
   private LoanStatus status;
   private BigDecimal principalAmount;
   private BigDecimal emiAmount;
   private Integer tenureMonths;
   private LocalDateTime createdAt;
}