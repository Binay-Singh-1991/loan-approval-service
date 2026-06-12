package com.bank.loans.controller;

import com.bank.loans.dto.StatusResponse;
import java.lang.management.ManagementFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * StatusController provides service health and status information for K8s probes.
 * Exposes service metadata and uptime information.
 */
@RestController
@RequestMapping("/api")
public class StatusController {

  private static final Logger log = LoggerFactory.getLogger(StatusController.class);
  private final String environment;

  public StatusController(@Value("${spring.profiles.active:development}") String environment) {
    this.environment = environment;
  }

  /**
   * Returns current service status and metadata.
   *
   * @return StatusResponse containing service name, version, environment, and uptime
   */
  @GetMapping("/status")
  public StatusResponse getStatus() {
    log.info("Retrieving service status");
    long uptimeSeconds = ManagementFactory.getRuntimeMXBean().getUptime() / 1000;
    return new StatusResponse(
        "loan-approval-service",
        "1.0.0-SNAPSHOT",
        environment,
        uptimeSeconds
    );
  }
}
