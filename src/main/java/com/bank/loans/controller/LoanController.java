package com.bank.loans.controller;

import com.bank.loans.dto.LoanApplicationRequest;
import com.bank.loans.dto.LoanDecisionResponse;
import com.bank.loans.service.LoanApprovalService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.bank.loans.annotation.RateLimited;

@RestController
@RequestMapping("/api/loans")
@Validated
public class LoanController {
    private static final Logger log = LoggerFactory.getLogger(LoanController.class);

    private final LoanApprovalService loanApprovalService;

    public LoanController(LoanApprovalService loanApprovalService) {
        this.loanApprovalService = loanApprovalService;
    }

    @PostMapping("/apply")
    public ResponseEntity<LoanDecisionResponse> applyForLoan(
            @Valid @RequestBody LoanApplicationRequest request) {
        log.info("Processing loan application for applicant: {}", request.getApplicantId());
        LoanDecisionResponse response = loanApprovalService.processApplication(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Evaluate endpoint with rate limiting applied via interceptor.
     *
     * @param request the loan application request
     * @return decision about the loan
     */
    @PostMapping("/evaluate")
    @RateLimited
    public ResponseEntity<LoanDecisionResponse> evaluate(
            @Valid @RequestBody LoanApplicationRequest request) {
        log.info("Evaluating loan application for applicant: {}", request.getApplicantId());
        LoanDecisionResponse response = loanApprovalService.processApplication(request);
        return ResponseEntity.ok(response);
    }
}