package com.bank.loans.controller;

import com.bank.loans.dto.LoanApplicationRequest;
import com.bank.loans.dto.LoanDecisionResponse;
import com.bank.loans.service.LoanApprovalService;
import com.bank.loans.config.RateLimitInterceptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Duration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@ExtendWith(MockitoExtension.class)
class LoanControllerTest {

    @Test
    void evaluate_rateLimitExceeded_returns429() throws Exception {
        LoanApprovalService mockService = mock(LoanApprovalService.class);
        when(mockService.processApplication(any()))
                .thenReturn(new LoanDecisionResponse(1L, "APPROVED", new BigDecimal("7.5"), "OK"));

        LoanController controller = new LoanController(mockService);
        // Use an interceptor configured for 10 requests per minute (default)
        RateLimitInterceptor interceptor = new RateLimitInterceptor(10, Duration.ofMinutes(1));

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .addInterceptors(interceptor)
                .build();

        // build JSON payload manually to avoid test-time Jackson dependency issues
        String json = "{\"applicantId\":\"app-1\",\"requestedAmount\":100000,\"creditScore\":720,\"annualIncome\":500000,\"employmentStatus\":\"SALARIED\"}";

        // First 10 requests should succeed
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(post("/api/loans/evaluate")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json)
                            .with(r -> {
                                r.setRemoteAddr("1.2.3.4");
                                return r;
                            }))
                    .andExpect(status().isOk());
        }

        // 11th request should be rate-limited
        mockMvc.perform(post("/api/loans/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(r -> {
                            r.setRemoteAddr("1.2.3.4");
                            return r;
                        }))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));
    }
}

