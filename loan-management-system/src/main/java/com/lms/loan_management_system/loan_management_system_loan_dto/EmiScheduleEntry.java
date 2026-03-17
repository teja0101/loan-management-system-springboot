package com.lms.loan_management_system.loan_management_system_loan_dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmiScheduleEntry {

   private Integer installmentNumber;
   private LocalDate dueDate;
   private BigDecimal emiAmount;
   private BigDecimal principalComponent;
   private BigDecimal interestComponent;
   private BigDecimal closingBalance;
}
