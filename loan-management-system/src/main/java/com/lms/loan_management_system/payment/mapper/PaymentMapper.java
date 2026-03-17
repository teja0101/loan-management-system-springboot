package com.lms.loan_management_system.payment.mapper;

import org.mapstruct.*;

import com.lms.loan_management_system.payment.dto.*;
import com.lms.loan_management_system.payment.entity.Payment;


@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface PaymentMapper {
 
    @Mapping(target = "loanId",     source = "loan.id")
    @Mapping(target = "loanNumber", source = "loan.loanNumber")
    @Mapping(target = "payerId",    source = "payer.id")
    @Mapping(target = "payerName",  expression = "java(payment.getPayer().getFullName())")
    @Mapping(target = "payerEmail", source = "payer.email")
    PaymentResponse toResponse(Payment payment);
 
    @Mapping(target = "loanNumber", source = "loan.loanNumber")
    @Mapping(target = "payerName",  expression = "java(payment.getPayer().getFullName())")
    PaymentSummaryResponse toSummaryResponse(Payment payment);
}
 