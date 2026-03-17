package com.lms.loan_management_system.loan_management_system_loan_dto;

import java.math.BigDecimal;

import com.lms.loan_management_system.loan_management_system_loan_entity.LoanType;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanApplicationRequest {
 
    @NotNull(message = "Loan type is required")
    private LoanType loanType;
 
    @NotNull(message = "Principal amount is required")
    @DecimalMin(value = "1000.00", message = "Minimum loan amount is 1,000")
    @DecimalMax(value = "10000000.00", message = "Maximum loan amount is 10,000,000")
    @Digits(integer = 13, fraction = 2, message = "Invalid amount format")
    private BigDecimal principalAmount;
 
    @NotNull(message = "Tenure is required")
    @Min(value = 3,   message = "Minimum tenure is 3 months")
    @Max(value = 360, message = "Maximum tenure is 360 months (30 years)")
    private Integer tenureMonths;
 
    @Size(max = 500, message = "Purpose must not exceed 500 characters")
    private String purpose;
}
 