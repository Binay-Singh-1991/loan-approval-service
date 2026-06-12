package com.bank.loans.service;

import java.math.BigDecimal;

/**
 * Decision returned by strategies and the engine. Converted to DTO at service boundary.
 */
public record LoanDecision(Long applicationId, String status, BigDecimal interestRate, String message) {
}

