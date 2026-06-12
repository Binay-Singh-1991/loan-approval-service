package com.bank.loans.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Default strategy used when no specific employment-based strategy applies
 * (includes UNEMPLOYED and RETIRED applicants and any others by fallback).
 */
@Component
public class DefaultLoanStrategy implements LoanDecisionStrategy {

    private static final Logger log = LoggerFactory.getLogger(DefaultLoanStrategy.class);

    @Override
    public boolean supports(String employmentStatus) {
        // Act as fallback for UNEMPLOYED / RETIRED and any unknown statuses
        if (employmentStatus == null) return true;
        return "UNEMPLOYED".equalsIgnoreCase(employmentStatus)
                || "RETIRED".equalsIgnoreCase(employmentStatus);
    }

    @Override
    public LoanDecision evaluate(LoanRequest request) {
        log.info("DefaultLoanStrategy evaluating applicant: {}", request.applicantId());

        Integer score = request.creditScore();
        if (score == null || score < 300) {
            return new LoanDecision(null, "REJECTED", null, "Credit score too low or not provided");
        } else if (score >= 750) {
            return new LoanDecision(null, "APPROVED", new BigDecimal("7.5"), "Excellent credit profile");
        } else if (score >= 600) {
            return new LoanDecision(null, "APPROVED", new BigDecimal("12.0"), "Standard credit profile");
        } else {
            return new LoanDecision(null, "REJECTED", null, "Credit score below minimum threshold");
        }
    }
}

