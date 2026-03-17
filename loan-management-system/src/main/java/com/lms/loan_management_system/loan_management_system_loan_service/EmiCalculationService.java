package com.lms.loan_management_system.loan_management_system_loan_service;

import org.springframework.stereotype.Service;

import com.lms.loan_management_system.loan_management_system_loan_dto.AmortizationScheduleResponse;
import com.lms.loan_management_system.loan_management_system_loan_dto.EmiScheduleEntry;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
 
/**
 * Stateless EMI computation using the REDUCING BALANCE (diminishing balance) method.
 *
 * <p>Formula:
 * <pre>
 *   r   = annual_rate / 12 / 100          (monthly rate as decimal)
 *   EMI = P * r * (1 + r)^n / ((1 + r)^n - 1)
 * </pre>
 *
 * <p>Where P = principal, n = tenure in months.
 *
 * <p>Each month's interest = outstanding_balance × r
 * Each month's principal  = EMI − interest
 * Outstanding balance decreases month over month → reducing balance.
 */
@Service
public class EmiCalculationService {
 
    private static final int SCALE      = 2;
    private static final int HIGH_SCALE = 10;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    private static final MathContext   MC       = new MathContext(15, ROUNDING);
 
    /**
     * Calculate monthly EMI for given principal, annual rate, and tenure.
     *
     * @param principal          loan principal (P)
     * @param annualInterestRate annual rate as percentage, e.g. 10.5 for 10.5%
     * @param tenureMonths       repayment period in months (n)
     * @return monthly EMI rounded to 2 decimal places
     */
    public BigDecimal calculateEmi(
            BigDecimal principal,
            BigDecimal annualInterestRate,
            int tenureMonths) {
 
        // r = annualRate / 12 / 100
        BigDecimal monthlyRate = annualInterestRate
                .divide(BigDecimal.valueOf(1200), HIGH_SCALE, ROUNDING);
 
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            // Zero-interest edge case: EMI = P / n
            return principal
                    .divide(BigDecimal.valueOf(tenureMonths), SCALE, ROUNDING);
        }
 
        // (1 + r)^n
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal compoundFactor = onePlusR.pow(tenureMonths, MC);
 
        // EMI = P * r * (1+r)^n / ((1+r)^n - 1)
        BigDecimal numerator   = principal.multiply(monthlyRate).multiply(compoundFactor, MC);
        BigDecimal denominator = compoundFactor.subtract(BigDecimal.ONE);
 
        return numerator.divide(denominator, SCALE, ROUNDING);
    }
 
    /**
     * Build a full month-by-month amortization schedule using reducing balance.
     *
     * @param loanNumber         loan reference number (for the response)
     * @param principal          original principal
     * @param annualInterestRate annual interest rate as percentage
     * @param tenureMonths       total number of installments
     * @param firstDueDate       due date of the 1st EMI (typically approval date + 1 month)
     * @return {@link AmortizationScheduleResponse} with schedule list
     */
    public AmortizationScheduleResponse buildSchedule(
            String loanNumber,
            BigDecimal principal,
            BigDecimal annualInterestRate,
            int tenureMonths,
            LocalDate firstDueDate) {
 
        BigDecimal monthlyRate = annualInterestRate
                .divide(BigDecimal.valueOf(1200), HIGH_SCALE, ROUNDING);
        BigDecimal emi = calculateEmi(principal, annualInterestRate, tenureMonths);
 
        List<EmiScheduleEntry> schedule = new ArrayList<>(tenureMonths);
        BigDecimal balance = principal.setScale(SCALE, ROUNDING);
        BigDecimal totalInterestAccrued = BigDecimal.ZERO;
 
        for (int i = 1; i <= tenureMonths; i++) {
            // Interest for this month on remaining balance
            BigDecimal interestComponent = balance.multiply(monthlyRate)
                    .setScale(SCALE, ROUNDING);
 
            BigDecimal principalComponent;
            BigDecimal closingBalance;
 
            if (i == tenureMonths) {
                // Last installment: clear any rounding residual
                principalComponent = balance;
                closingBalance     = BigDecimal.ZERO;
            } else {
                principalComponent = emi.subtract(interestComponent);
                closingBalance     = balance.subtract(principalComponent)
                        .setScale(SCALE, ROUNDING);
            }
 
            totalInterestAccrued = totalInterestAccrued.add(interestComponent);
 
            schedule.add(EmiScheduleEntry.builder()
                    .installmentNumber(i)
                    .dueDate(firstDueDate.plusMonths(i - 1L))
                    .emiAmount(emi)
                    .principalComponent(principalComponent)
                    .interestComponent(interestComponent)
                    .closingBalance(closingBalance)
                    .build());
 
            balance = closingBalance;
        }
 
        BigDecimal totalPayable = principal.add(totalInterestAccrued)
                .setScale(SCALE, ROUNDING);
 
        return AmortizationScheduleResponse.builder()
                .loanNumber(loanNumber)
                .principalAmount(principal)
                .annualInterestRate(annualInterestRate)
                .tenureMonths(tenureMonths)
                .monthlyEmi(emi)
                .totalInterest(totalInterestAccrued.setScale(SCALE, ROUNDING))
                .totalPayable(totalPayable)
                .schedule(schedule)
                .build();
    }
}
 