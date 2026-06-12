package com.bank.loans.dto;

/**
 * StatusResponse DTO for service health and status information.
 * Immutable record containing service metadata for K8s health probes.
 */
public record StatusResponse(
    String serviceName,
    String version,
    String environment,
    long uptimeSeconds
) {}
