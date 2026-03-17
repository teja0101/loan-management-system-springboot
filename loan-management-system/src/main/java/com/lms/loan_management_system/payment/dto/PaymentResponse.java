package com.lms.loan_management_system.payment.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

import com.lms.loan_management_system.payment.entity.PaymentMode;
import com.lms.loan_management_system.payment.entity.PaymentStatus;


 
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {
 
    private Long id;
    private String paymentReference;
 
    // Loan summary
    private Long loanId;
    private String loanNumber;
 
    // Payer summary
    private Long payerId;
    private String payerName;
    private String payerEmail;
 
    private BigDecimal amountPaid;
    private BigDecimal principalComponent;
    private BigDecimal interestComponent;
    private BigDecimal outstandingBalanceAfter;
 
    private Integer installmentNumber;
    private PaymentMode paymentMode;
    private PaymentStatus status;
 
    private String transactionReference;
    private String failureReason;
    private String remarks;
 
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}
 