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
public class PaymentSummaryResponse {
 
    private Long id;
    private String paymentReference;
    private String loanNumber;
    private String payerName;
    private BigDecimal amountPaid;
    private Integer installmentNumber;
    private PaymentMode paymentMode;
    private PaymentStatus status;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}
 