package com.lms.loan_management_system.loan_management_system_loan_dto;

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
public class LoanApprovalRequest {
 
    @NotNull(message = "Approval decision is required")
    private Boolean approved;
 
    @Size(max = 500, message = "Remarks must not exceed 500 characters")
    private String remarks;
}
