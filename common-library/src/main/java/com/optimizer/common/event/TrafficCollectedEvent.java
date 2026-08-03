package com.optimizer.common.event;

import java.time.Instant;

public record TrafficCollectedEvent(
    String traceId,
    String endpoint,
    String method,
    long latencyMs,
    int statusCode,
    long responseSizeBytes,
    int dbQueryCount,
    long dbQueryDurationMs,
    int externalCallCount,
    double cpuUsage,
    double memoryUsage,
    Instant timestamp
) {}
