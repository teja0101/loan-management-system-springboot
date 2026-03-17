package com.lms.loan_management_system.payment.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.User;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_repository.UserRepository;
import com.lms.loan_management_system.loan_management_system_common_exception.BadRequestException;
import com.lms.loan_management_system.loan_management_system_common_exception.ResourceNotFoundException;
import com.lms.loan_management_system.loan_management_system_common_exception.UnauthorizedException;
import com.lms.loan_management_system.loan_management_system_loan_entity.Loan;
import com.lms.loan_management_system.loan_management_system_loan_entity.LoanStatus;
import com.lms.loan_management_system.loan_management_system_loan_repository.LoanRepository;
import com.lms.loan_management_system.payment.dto.*;
import com.lms.loan_management_system.payment.entity.Payment;
import com.lms.loan_management_system.payment.entity.PaymentStatus;
import com.lms.loan_management_system.payment.mapper.PaymentMapper;
import com.lms.loan_management_system.payment.repository.PaymentRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
 
@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {
 
    private static final int SCALE   = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
 
    private final PaymentRepository paymentRepository;
    private final LoanRepository    loanRepository;
    private final UserRepository    userRepository;
    private final PaymentMapper     paymentMapper;
 
    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            LoanRepository loanRepository,
            UserRepository userRepository,
            PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.loanRepository    = loanRepository;
        this.userRepository    = userRepository;
        this.paymentMapper     = paymentMapper;
    }
 
    // ─── Make Payment (CUSTOMER) ─────────────────────────────────────────────
 
    @Override
    @Transactional
    public PaymentResponse makePayment(Long payerId, PaymentRequest request) {
 
        User payer = fetchUser(payerId);
        Loan loan  = fetchLoanWithDetails(request.getLoanId());
 
        // ── Business guards ──────────────────────────────────────────────────
 
        // Only the loan applicant can make payments
        if (!loan.getApplicant().getId().equals(payerId)) {
            throw new UnauthorizedException(
                    "You are not authorised to make payments for this loan.");
        }
 
        // Loan must be APPROVED to accept payments
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new BadRequestException(
                    "Payments can only be made on APPROVED loans. "
                    + "Current status: " + loan.getStatus());
        }
 
        // Overpayment guard — cannot pay more than outstanding balance
        BigDecimal outstanding = loan.getOutstandingBalance();
        if (request.getAmountPaid().compareTo(outstanding) > 0) {
            throw new BadRequestException(
                    "Payment amount ₹" + request.getAmountPaid()
                    + " exceeds outstanding balance ₹" + outstanding);
        }
 
        // ── Compute principal / interest split using reducing balance ────────
 
        BigDecimal monthlyRate = loan.getAnnualInterestRate()
                .divide(BigDecimal.valueOf(1200), 10, ROUNDING);
 
        BigDecimal interestComponent = outstanding.multiply(monthlyRate)
                .setScale(SCALE, ROUNDING);
        BigDecimal principalComponent = request.getAmountPaid()
                .subtract(interestComponent)
                .setScale(SCALE, ROUNDING);
 
        // Ensure principal component never goes negative (e.g. partial payment < interest due)
        if (principalComponent.compareTo(BigDecimal.ZERO) < 0) {
            principalComponent = BigDecimal.ZERO;
            interestComponent  = request.getAmountPaid();
        }
 
        BigDecimal newOutstanding = outstanding
                .subtract(principalComponent)
                .setScale(SCALE, ROUNDING);
 
        long installmentNumber = paymentRepository
                .countByLoanIdAndStatus(loan.getId(), PaymentStatus.SUCCESS) + 1;
 
        // ── Build and persist payment ────────────────────────────────────────
 
        Payment payment = Payment.builder()
                .paymentReference(generatePaymentReference())
                .loan(loan)
                .payer(payer)
                .amountPaid(request.getAmountPaid())
                .principalComponent(principalComponent)
                .interestComponent(interestComponent)
                .outstandingBalanceAfter(newOutstanding)
                .installmentNumber((int) installmentNumber)
                .paymentMode(request.getPaymentMode())
                .status(PaymentStatus.SUCCESS)
                .transactionReference(request.getTransactionReference())
                .remarks(request.getRemarks())
                .paidAt(LocalDateTime.now())
                .build();
 
        Payment saved = paymentRepository.save(payment);
 
        // ── Update loan outstanding balance ──────────────────────────────────
 
        loan.setOutstandingBalance(newOutstanding);
 
        // Auto-close loan when fully repaid
        if (newOutstanding.compareTo(BigDecimal.ZERO) == 0) {
            loan.setStatus(LoanStatus.CLOSED);
            log.info("Loan [{}] fully repaid and auto-closed.", loan.getLoanNumber());
        }
 
        loanRepository.save(loan);
 
        log.info("Payment [{}] of ₹{} processed for loan [{}] by user id={}",
                saved.getPaymentReference(), saved.getAmountPaid(),
                loan.getLoanNumber(), payerId);
 
        return paymentMapper.toResponse(saved);
    }
 
    // ─── Customer Views ───────────────────────────────────────────────────────
 
    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getMyPaymentById(Long paymentId, Long payerId) {
        Payment payment = fetchPaymentWithDetails(paymentId);
        assertPayerOwnership(payment, payerId);
        return paymentMapper.toResponse(payment);
    }
 
    @Override
    @Transactional(readOnly = true)
    public Page<PaymentSummaryResponse> getMyPayments(Long payerId, Pageable pageable) {
        return paymentRepository
                .findByPayerId(payerId, pageable)
                .map(paymentMapper::toSummaryResponse);
    }
 
    // ─── Loan Payments ────────────────────────────────────────────────────────
 
    @Override
    @Transactional(readOnly = true)
    public Page<PaymentSummaryResponse> getPaymentsByLoanId(
            Long loanId, Long requesterId, boolean isAdmin, Pageable pageable) {
 
        if (!isAdmin) {
            Loan loan = fetchLoanWithDetails(loanId);
            assertLoanOwnership(loan, requesterId);
        }
 
        return paymentRepository
                .findByLoanId(loanId, pageable)
                .map(paymentMapper::toSummaryResponse);
    }
 
    @Override
    @Transactional(readOnly = true)
    public LoanPaymentSummaryResponse getLoanPaymentSummary(
            Long loanId, Long requesterId, boolean isAdmin) {
 
        Loan loan = fetchLoanWithDetails(loanId);
 
        if (!isAdmin) {
            assertLoanOwnership(loan, requesterId);
        }
 
        BigDecimal totalPaid = paymentRepository.sumSuccessfulPaymentsByLoanId(loanId);
        long installmentsPaid = paymentRepository
                .countByLoanIdAndStatus(loanId, PaymentStatus.SUCCESS);
 
        BigDecimal totalInterestPaid = paymentRepository
                .findSuccessfulPaymentsByLoanIdOrdered(loanId)
                .stream()
                .map(Payment::getInterestComponent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
 
        BigDecimal totalPrincipalPaid = totalPaid.subtract(totalInterestPaid);
        int remainingInstallments     = loan.getTenureMonths() - (int) installmentsPaid;
 
        return LoanPaymentSummaryResponse.builder()
                .loanNumber(loan.getLoanNumber())
                .principalAmount(loan.getPrincipalAmount())
                .totalPayable(loan.getTotalPayable())
                .totalPaid(totalPaid)
                .totalOutstanding(loan.getOutstandingBalance())
                .totalInterestPaid(totalInterestPaid)
                .totalPrincipalPaid(totalPrincipalPaid)
                .totalInstallmentsPaid((int) installmentsPaid)
                .totalInstallments(loan.getTenureMonths())
                .remainingInstallments(Math.max(remainingInstallments, 0))
                .build();
    }
 
    // ─── Admin Views ──────────────────────────────────────────────────────────
 
    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long paymentId) {
        return paymentMapper.toResponse(fetchPaymentWithDetails(paymentId));
    }
 
    @Override
    @Transactional(readOnly = true)
    public Page<PaymentSummaryResponse> searchPayments(
            String status, String keyword, Pageable pageable) {
 
        PaymentStatus parsedStatus = parseStatus(status);
        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;
 
        return paymentRepository
                .searchPayments(parsedStatus, kw, pageable)
                .map(paymentMapper::toSummaryResponse);
    }
 
    // ─── Private Helpers ──────────────────────────────────────────────────────
 
    private String generatePaymentReference() {
        long sequence = paymentRepository.count() + 1;
        String year   = String.valueOf(LocalDate.now().getYear());
        return String.format("PAY-%s-%08d", year, sequence);
    }
 
    private Payment fetchPaymentWithDetails(Long paymentId) {
        return paymentRepository.findByIdWithDetails(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment", String.valueOf(paymentId)));
    }
 
    private Loan fetchLoanWithDetails(Long loanId) {
        return loanRepository.findByIdWithDetails(loanId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Loan", String.valueOf(loanId)));
    }
 
    private User fetchUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", String.valueOf(userId)));
    }
 
    private void assertPayerOwnership(Payment payment, Long payerId) {
        if (!payment.getPayer().getId().equals(payerId)) {
            throw new UnauthorizedException(
                    "You do not have permission to access this payment.");
        }
    }
 
    private void assertLoanOwnership(Loan loan, Long requesterId) {
        if (!loan.getApplicant().getId().equals(requesterId)) {
            throw new UnauthorizedException(
                    "You do not have permission to access payments for this loan.");
        }
    }
 
    private PaymentStatus parseStatus(String status) {
        if (!StringUtils.hasText(status)) return null;
        try {
            return PaymentStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid payment status: " + status);
        }
    }
}
 
