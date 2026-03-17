package com.lms.loan_management_system.loan_management_system_loan_repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lms.loan_management_system.loan_management_system_loan_entity.Loan;
import com.lms.loan_management_system.loan_management_system_loan_entity.LoanStatus;
import com.lms.loan_management_system.loan_management_system_loan_entity.LoanType;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
 
    /** Find by system-generated loan reference number. */
    Optional<Loan> findByLoanNumber(String loanNumber);
 
    /** All loans for a specific customer (paginated). */
    Page<Loan> findByApplicantId(Long applicantId, Pageable pageable);
 
    /** All loans for a specific customer filtered by status. */
    Page<Loan> findByApplicantIdAndStatus(Long applicantId, LoanStatus status, Pageable pageable);
 
    /** Admin view — all loans filtered by status. */
    Page<Loan> findByStatus(LoanStatus status, Pageable pageable);
 
    /** Admin view — all loans filtered by type. */
    Page<Loan> findByLoanType(LoanType loanType, Pageable pageable);
 
    /** Count of active PENDING loans for a customer — limits simultaneous applications. */
    long countByApplicantIdAndStatus(Long applicantId, LoanStatus status);
 
    /** Check duplicate pending application for same type. */
    boolean existsByApplicantIdAndLoanTypeAndStatus(
            Long applicantId, LoanType loanType, LoanStatus status);
 
    /** Full-detail fetch with applicant join to avoid N+1. */
    @Query("""
            SELECT l FROM Loan l
            JOIN FETCH l.applicant
            LEFT JOIN FETCH l.reviewedBy
            WHERE l.id = :id
            """)
    Optional<Loan> findByIdWithDetails(@Param("id") Long id);
 
    /** Admin search across applicant name / email / loan number. */
    @Query("""
            SELECT l FROM Loan l
            JOIN FETCH l.applicant u
            WHERE (:status   IS NULL OR l.status   = :status)
              AND (:loanType  IS NULL OR l.loanType = :loanType)
              AND (:keyword   IS NULL
                   OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.lastName)  LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.email)     LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(l.loanNumber) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Loan> searchLoans(
            @Param("status")   LoanStatus status,
            @Param("loanType") LoanType loanType,
            @Param("keyword")  String keyword,
            Pageable pageable);
}
 
