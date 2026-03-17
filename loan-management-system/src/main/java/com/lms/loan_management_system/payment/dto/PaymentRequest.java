package com.lms.loan_management_system.payment.dto;

import jakarta.validation.constraints.*;
import lombok.*;
 
import java.math.BigDecimal;

import com.lms.loan_management_system.payment.entity.PaymentMode;
 
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequest {
 
    @NotNull(message = "Loan ID is required")
    private Long loanId;
 
    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "1.00", message = "Payment amount must be at least 1")
    @Digits(integer = 13, fraction = 2, message = "Invalid amount format")
    private BigDecimal amountPaid;
 
    @NotNull(message = "Payment mode is required")
    private PaymentMode paymentMode;
 
    @Size(max = 100, message = "Transaction reference must not exceed 100 characters")
    private String transactionReference;
 
    @Size(max = 500, message = "Remarks must not exceed 500 characters")
    private String remarks;
}
 