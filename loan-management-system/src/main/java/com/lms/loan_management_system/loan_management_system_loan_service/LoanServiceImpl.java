package com.lms.loan_management_system.loan_management_system_loan_service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.User;
import com.lms.loan_management_system.loan_management_system_common_exception.BadRequestException;
import com.lms.loan_management_system.loan_management_system_common_exception.ResourceNotFoundException;
import com.lms.loan_management_system.loan_management_system_common_exception.UnauthorizedException;
import com.lms.loan_management_system.loan_management_system_loan_dto.AmortizationScheduleResponse;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanApplicationRequest;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanApprovalRequest;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanResponse;
import com.lms.loan_management_system.loan_management_system_loan_dto.LoanSummaryResponse;
import com.lms.loan_management_system.loan_management_system_loan_entity.Loan;
import com.lms.loan_management_system.loan_management_system_loan_entity.LoanStatus;
import com.lms.loan_management_system.loan_management_system_loan_entity.LoanType;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_repository.UserRepository;
import com.lms.loan_management_system.loan_management_system_loan_repository.LoanRepository;
import com.lms.loan_management_system.loan_management_system_loan_mapper.LoanMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
 
@Slf4j
@Service
public class LoanServiceImpl implements LoanService {
 
    /** Default interest rates per loan type (% per annum). Externalise to DB/config as needed. */
    private static final Map<LoanType, BigDecimal> DEFAULT_RATES = Map.of(
            LoanType.PERSONAL, new BigDecimal("12.50"),
            LoanType.HOME,     new BigDecimal("8.75"),
            LoanType.CAR,      new BigDecimal("9.50")
    );
 
    /** Maximum concurrent PENDING applications per customer. */
    private static final long MAX_PENDING_LOANS = 3L;
 
    private final LoanRepository        loanRepository;
    private final UserRepository        userRepository;
    private final EmiCalculationService emiService;
    private final LoanMapper            loanMapper;
 
    public LoanServiceImpl(
            LoanRepository loanRepository,
            UserRepository userRepository,
            EmiCalculationService emiService,
            LoanMapper loanMapper) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.emiService     = emiService;
        this.loanMapper     = loanMapper;
    }
 
    // ─── Apply for Loan (CUSTOMER) ───────────────────────────────────────────
 
    @Override
    @Transactional
    public LoanResponse applyForLoan(Long applicantId, LoanApplicationRequest request) {
 
        User applicant = fetchUser(applicantId);
 
        // Guard: limit simultaneous pending applications
        long pendingCount = loanRepository.countByApplicantIdAndStatus(
                applicantId, LoanStatus.PENDING);
        if (pendingCount >= MAX_PENDING_LOANS) {
            throw new BadRequestException(
                    "You already have " + pendingCount + " pending loan applications. "
                    + "Please wait for a decision before applying again.");
        }
 
        // Guard: no duplicate pending application for the same loan type
        boolean duplicatePending = loanRepository.existsByApplicantIdAndLoanTypeAndStatus(
                applicantId, request.getLoanType(), LoanStatus.PENDING);
        if (duplicatePending) {
            throw new BadRequestException(
                    "You already have a pending " + request.getLoanType()
                    + " loan application. Please wait for a decision.");
        }
 
        BigDecimal interestRate = DEFAULT_RATES.get(request.getLoanType());
 
        Loan loan = Loan.builder()
                .loanNumber(generateLoanNumber())
                .applicant(applicant)
                .loanType(request.getLoanType())
                .status(LoanStatus.PENDING)
                .principalAmount(request.getPrincipalAmount())
                .annualInterestRate(interestRate)
                .tenureMonths(request.getTenureMonths())
                .purpose(request.getPurpose())
                .outstandingBalance(request.getPrincipalAmount())
                .build();
 
        Loan saved = loanRepository.save(loan);
        log.info("Loan application [{}] submitted by user id={}", saved.getLoanNumber(), applicantId);
 
        return loanMapper.toResponse(saved);
    }
 
    // ─── Customer Views ───────────────────────────────────────────────────────
 
    @Override
    @Transactional(readOnly = true)
    public LoanResponse getMyLoan(Long loanId, Long applicantId) {
        Loan loan = fetchLoanWithDetails(loanId);
        assertOwnership(loan, applicantId);
        return loanMapper.toResponse(loan);
    }
 
    @Override
    @Transactional(readOnly = true)
    public Page<LoanSummaryResponse> getMyLoans(Long applicantId, Pageable pageable) {
        return loanRepository
                .findByApplicantId(applicantId, pageable)
                .map(loanMapper::toSummaryResponse);
    }
 
    // ─── Admin Views ──────────────────────────────────────────────────────────
 
    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long loanId) {
        return loanMapper.toResponse(fetchLoanWithDetails(loanId));
    }
 
    @Override
    @Transactional(readOnly = true)
    public Page<LoanSummaryResponse> searchLoans(
            String status, String loanType, String keyword, Pageable pageable) {
 
        LoanStatus parsedStatus = parseEnum(LoanStatus.class, status, "status");
        LoanType   parsedType   = parseEnum(LoanType.class,   loanType, "loanType");
        String     kw           = StringUtils.hasText(keyword) ? keyword.trim() : null;
 
        return loanRepository
                .searchLoans(parsedStatus, parsedType, kw, pageable)
                .map(loanMapper::toSummaryResponse);
    }
 
    // ─── Review Loan (ADMIN) ──────────────────────────────────────────────────
 
    @Override
    @Transactional
    public LoanResponse reviewLoan(Long loanId, Long reviewerId, LoanApprovalRequest request) {
 
        Loan loan = fetchLoanWithDetails(loanId);
        User reviewer = fetchUser(reviewerId);
 
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BadRequestException(
                    "Loan [" + loan.getLoanNumber() + "] is not in PENDING status. "
                    + "Current status: " + loan.getStatus());
        }
 
        loan.setReviewedBy(reviewer);
        loan.setReviewedAt(LocalDateTime.now());
 
        if (Boolean.TRUE.equals(request.getApproved())) {
            approveAndComputeFinancials(loan, request.getRemarks());
        } else {
            rejectLoan(loan, request.getRemarks());
        }
 
        Loan updated = loanRepository.save(loan);
        log.info("Loan [{}] {} by admin id={}",
                updated.getLoanNumber(), updated.getStatus(), reviewerId);
 
        return loanMapper.toResponse(updated);
    }
 
    // ─── Close Loan (ADMIN) ───────────────────────────────────────────────────
 
    @Override
    @Transactional
    public LoanResponse closeLoan(Long loanId, Long adminId) {
 
        Loan loan = fetchLoanWithDetails(loanId);
 
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new BadRequestException(
                    "Only APPROVED loans can be closed. Current status: " + loan.getStatus());
        }
 
        loan.setStatus(LoanStatus.CLOSED);
        loan.setOutstandingBalance(BigDecimal.ZERO);
 
        Loan updated = loanRepository.save(loan);
        log.info("Loan [{}] closed by admin id={}", updated.getLoanNumber(), adminId);
 
        return loanMapper.toResponse(updated);
    }
 
    // ─── Amortization Schedule ────────────────────────────────────────────────
 
    @Override
    @Transactional(readOnly = true)
    public AmortizationScheduleResponse getAmortizationSchedule(
            Long loanId, Long requesterId, boolean isAdmin) {
 
        Loan loan = fetchLoanWithDetails(loanId);
 
        if (!isAdmin) {
            assertOwnership(loan, requesterId);
        }
 
        if (loan.getStatus() == LoanStatus.PENDING || loan.getStatus() == LoanStatus.REJECTED) {
            throw new BadRequestException(
                    "Amortization schedule is only available for APPROVED or CLOSED loans.");
        }
 
        LocalDate firstDueDate = loan.getDisbursementDate() != null
                ? loan.getDisbursementDate().plusMonths(1)
                : LocalDate.now().plusMonths(1);
 
        return emiService.buildSchedule(
                loan.getLoanNumber(),
                loan.getPrincipalAmount(),
                loan.getAnnualInterestRate(),
                loan.getTenureMonths(),
                firstDueDate
        );
    }
 
    // ─── Private Helpers ──────────────────────────────────────────────────────
 
    private void approveAndComputeFinancials(Loan loan, String remarks) {
        BigDecimal emi = emiService.calculateEmi(
                loan.getPrincipalAmount(),
                loan.getAnnualInterestRate(),
                loan.getTenureMonths()
        );
 
        BigDecimal totalPayable = emi.multiply(
                BigDecimal.valueOf(loan.getTenureMonths()));
        BigDecimal totalInterest = totalPayable.subtract(loan.getPrincipalAmount());
 
        LocalDate disbursementDate = LocalDate.now();
        LocalDate maturityDate     = disbursementDate.plusMonths(loan.getTenureMonths());
 
        loan.setStatus(LoanStatus.APPROVED);
        loan.setEmiAmount(emi);
        loan.setTotalInterest(totalInterest);
        loan.setTotalPayable(totalPayable);
        loan.setOutstandingBalance(loan.getPrincipalAmount());
        loan.setDisbursementDate(disbursementDate);
        loan.setMaturityDate(maturityDate);
        loan.setApprovalRemarks(remarks);
    }
 
    private void rejectLoan(Loan loan, String remarks) {
        if (!StringUtils.hasText(remarks)) {
            throw new BadRequestException("A rejection reason is required.");
        }
        loan.setStatus(LoanStatus.REJECTED);
        loan.setRejectionReason(remarks);
    }
 
    private String generateLoanNumber() {
        String year = String.valueOf(LocalDate.now().getYear());
        // Pad the total loan count to 8 digits — unique and sequential
        long sequence = loanRepository.count() + 1;
        return String.format("LN-%s-%08d", year, sequence);
    }
 
    private Loan fetchLoanWithDetails(Long loanId) {
        return loanRepository.findByIdWithDetails(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", String.valueOf(loanId)));
    }
 
    private User fetchUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", String.valueOf(userId)));
    }
 
    private void assertOwnership(Loan loan, Long applicantId) {
        if (!loan.getApplicant().getId().equals(applicantId)) {
            throw new UnauthorizedException(
                    "You do not have permission to access this loan.");
        }
    }
 
    private <E extends Enum<E>> E parseEnum(Class<E> enumClass, String value, String fieldName) {
        if (!StringUtils.hasText(value)) return null;
        try {
            return Enum.valueOf(enumClass, value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid value '" + value + "' for field: " + fieldName);
        }
    }
}
 