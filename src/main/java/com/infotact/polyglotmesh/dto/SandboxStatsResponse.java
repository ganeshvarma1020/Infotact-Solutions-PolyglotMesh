package com.infotact.polyglotmesh.dto;

/**
 * Aggregated telemetry summary for sandbox script executions stored in the audit log.
 */
public record SandboxStatsResponse(
    long totalExecutions,
    long successCount,
    long resourceLimitCount,
    long timeoutCount,
    long securityOrRuntimeErrorCount,
    long syntaxErrorCount,
    double averageDurationMs
) {}
