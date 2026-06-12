package com.bank.loans.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_applications")
public class LoanApplication {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String applicantId;
	private BigDecimal requestedAmount;
	private Integer creditScore;
	private BigDecimal annualIncome;
	private String employmentStatus;
	private String status;
	private BigDecimal interestRate;
	private LocalDateTime createdAt;
	private String rejectionReason;

	// No-args constructor
	public LoanApplication() {
	}

	// Getters
	public Long getId() {
		return id;
	}

	public String getApplicantId() {
		return applicantId;
	}

	public BigDecimal getRequestedAmount() {
		return requestedAmount;
	}

	public Integer getCreditScore() {
		return creditScore;
	}

	public BigDecimal getAnnualIncome() {
		return annualIncome;
	}

	public String getEmploymentStatus() {
		return employmentStatus;
	}

	public String getStatus() {
		return status;
	}

	public BigDecimal getInterestRate() {
		return interestRate;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public String getRejectionReason() {
		return rejectionReason;
	}

	// Setters
	public void setId(Long id) {
		this.id = id;
	}

	public void setApplicantId(String applicantId) {
		this.applicantId = applicantId;
	}

	public void setRequestedAmount(BigDecimal requestedAmount) {
		this.requestedAmount = requestedAmount;
	}

	public void setCreditScore(Integer creditScore) {
		this.creditScore = creditScore;
	}

	public void setAnnualIncome(BigDecimal annualIncome) {
		this.annualIncome = annualIncome;
	}

	public void setEmploymentStatus(String employmentStatus) {
		this.employmentStatus = employmentStatus;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setInterestRate(BigDecimal interestRate) {
		this.interestRate = interestRate;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public void setRejectionReason(String rejectionReason) {
		this.rejectionReason = rejectionReason;
	}

	// PrePersist lifecycle hook
	@PrePersist
	protected void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}
}