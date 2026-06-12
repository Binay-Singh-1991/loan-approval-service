package com.bank.loans.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Engine that selects an appropriate LoanDecisionStrategy and delegates evaluation.
 */
@Component
public class LoanDecisionEngine {

    private static final Logger log = LoggerFactory.getLogger(LoanDecisionEngine.class);

    private final List<LoanDecisionStrategy> strategies;

    public LoanDecisionEngine(List<LoanDecisionStrategy> strategies) {
        this.strategies = strategies;
    }

    /**
     * Evaluate the loan request by delegating to an appropriate strategy.
     *
     * @param request the loan request
     * @return loan decision
     */
    public LoanDecision evaluate(LoanRequest request) {
        log.info("Processing loan decision for applicant: {}", request.applicantId());

        for (LoanDecisionStrategy s : strategies) {
            try {
                if (s.supports(request.employmentStatus())) {
                    return s.evaluate(request);
                }
            } catch (Exception e) {
                log.error("Strategy {} failed: {}", s.getClass().getSimpleName(), e.getMessage(), e);
            }
        }

        // As a safety fallback try any strategy that claims to support everything
        for (LoanDecisionStrategy s : strategies) {
            try {
                if (s.supports(null)) {
                    return s.evaluate(request);
                }
            } catch (Exception e) {
                // swallow and continue
            }
        }

        throw new IllegalStateException("No loan decision strategy available");
    }
}

