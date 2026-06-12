package com.bank.loans.service;

import com.bank.loans.domain.LoanApplication;
import com.bank.loans.dto.LoanApplicationRequest;
import com.bank.loans.dto.LoanDecisionResponse;
import com.bank.loans.repository.LoanApplicationRepository;
import com.bank.loans.service.LoanDecisionEngine;
import com.bank.loans.service.LoanRequest;
import com.bank.loans.service.LoanDecision;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoanApprovalService {

	private static final Logger log = LoggerFactory.getLogger(LoanApprovalService.class);
	private final LoanApplicationRepository loanApplicationRepository;
	private final LoanDecisionEngine loanDecisionEngine;

	public LoanApprovalService(LoanApplicationRepository loanApplicationRepository, LoanDecisionEngine loanDecisionEngine) {
		this.loanApplicationRepository = loanApplicationRepository;
		this.loanDecisionEngine = loanDecisionEngine;
	}

	/**
	 * Processes the incoming loan application by delegating decision logic to the LoanDecisionEngine.
	 *
	 * @param request incoming loan application request
	 * @return loan decision response
	 */
	public LoanDecisionResponse processApplication(LoanApplicationRequest request) {
		log.info("Processing loan application for applicant: {}", request.getApplicantId());

		LoanApplication application = new LoanApplication();

		LoanRequest lr = new LoanRequest(
				request.getApplicantId(),
				request.getCreditScore(),
				request.getRequestedAmount(),
				request.getAnnualIncome(),
				request.getEmploymentStatus()
		);

		LoanDecision decision = loanDecisionEngine.evaluate(lr);

		return new LoanDecisionResponse(decision.applicationId(), decision.status(), decision.interestRate(), decision.message());
	}

	/**
	 * Retrieves all loan applications for a given applicant.
	 * Results are sorted by creation date in descending order (newest first).
	 *
	 * @param applicantId the applicant's unique identifier
	 * @return list of loan applications sorted by creation date descending
	 */
	public List<LoanApplication> getApplicationsForApplicant(String applicantId) {
		log.info("Retrieving all loan applications for applicant: {}", applicantId);

		return loanApplicationRepository.findByApplicantId(applicantId).stream()
			.sorted((app1, app2) -> {
				LocalDateTime date1 = app1.getCreatedAt();
				LocalDateTime date2 = app2.getCreatedAt();
				if (date1 == null && date2 == null) {
					return 0;
				}
				if (date1 == null) {
					return 1; // null dates go to end
				}
				if (date2 == null) {
					return -1; // null dates go to end
				}
				return date2.compareTo(date1); // descending order
			})
			.toList();
	}
}