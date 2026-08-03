package com.optimizer.common.event;

import java.time.Instant;

public record MetricsCalculatedEvent(
    String endpoint,
    String method,
    long totalRequests,
    double p95LatencyMs,
    double p99LatencyMs,
    double errorRate,
    double throughput,
    double avgPayloadSize,
    Instant windowStart,
    Instant windowEnd
) {}
