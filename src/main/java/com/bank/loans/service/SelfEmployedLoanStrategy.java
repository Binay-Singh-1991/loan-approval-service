package com.bank.loans.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Loan decision strategy for self-employed applicants.
 */
@Component
public class SelfEmployedLoanStrategy implements LoanDecisionStrategy {

    private static final Logger log = LoggerFactory.getLogger(SelfEmployedLoanStrategy.class);

    @Override
    public boolean supports(String employmentStatus) {
        return "SELF_EMPLOYED".equalsIgnoreCase(employmentStatus) || "SELF-EMPLOYED".equalsIgnoreCase(employmentStatus);
    }

    @Override
    public LoanDecision evaluate(LoanRequest request) {
        log.info("SelfEmployedLoanStrategy evaluating applicant: {}", request.applicantId());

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

