package com.bank.loans.service;

/**
 * Strategy interface for loan decision evaluation.
 */
public interface LoanDecisionStrategy {

    /**
     * Evaluate the given loan request and return a decision.
     *
     * @param request the loan request
     * @return the loan decision
     */
    LoanDecision evaluate(LoanRequest request);

    /**
     * Whether this strategy supports the provided employment status.
     * Default implementations may return true to act as a fallback strategy.
     *
     * @param employmentStatus employment status string (e.g. "SALARIED")
     * @return true if this strategy should be used for the status
     */
    default boolean supports(String employmentStatus) {
        return false;
    }
}

