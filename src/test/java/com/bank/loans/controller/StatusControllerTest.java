package com.bank.loans.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class StatusControllerTest {

  @Test
  void getStatus_returnsServiceMetadata_withHttp200() throws Exception {
    // Arrange
    StatusController controller = new StatusController("development");
    MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

    // Act & Assert
    mockMvc.perform(get("/api/status"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.serviceName").value("loan-approval-service"));
  }
}
