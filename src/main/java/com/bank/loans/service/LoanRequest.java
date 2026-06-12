package com.bank.loans.service;

import java.math.BigDecimal;

/**
 * Simple request record used by the decision engine.
 */
public record LoanRequest(
        String applicantId,
        Integer creditScore,
        BigDecimal requestedAmount,
        BigDecimal annualIncome,
        String employmentStatus
) {
}

