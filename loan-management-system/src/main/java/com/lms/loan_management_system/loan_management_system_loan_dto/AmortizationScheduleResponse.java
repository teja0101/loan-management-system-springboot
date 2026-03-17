package com.lms.loan_management_system.loan_management_system_loan_dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AmortizationScheduleResponse {

   private String loanNumber;
   private BigDecimal principalAmount;
   private BigDecimal annualInterestRate;
   private Integer tenureMonths;
   private BigDecimal monthlyEmi;
   private BigDecimal totalInterest;
   private BigDecimal totalPayable;

   private List<EmiScheduleEntry> schedule;
}
