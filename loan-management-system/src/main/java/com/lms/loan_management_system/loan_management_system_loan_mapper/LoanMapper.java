package com.lms.loan_management_system.loan_management_system_loan_mapper;

import com.lms.loan_management_system.loan_management_system_loan_dto.LoanResponse;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanSummaryResponse;
import com.lms.loan_management_system.loan_management_system_loan_entity.Loan;

import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface LoanMapper {
 
    @Mapping(target = "applicantId",    source = "applicant.id")
    @Mapping(target = "applicantName",  expression = "java(loan.getApplicant().getFullName())")
    @Mapping(target = "applicantEmail", source = "applicant.email")
    @Mapping(target = "reviewedByName",
             expression = "java(loan.getReviewedBy() != null ? loan.getReviewedBy().getFullName() : null)")
    LoanResponse toResponse(Loan loan);
 
    @Mapping(target = "applicantName", expression = "java(loan.getApplicant().getFullName())")
    LoanSummaryResponse toSummaryResponse(Loan loan);
}