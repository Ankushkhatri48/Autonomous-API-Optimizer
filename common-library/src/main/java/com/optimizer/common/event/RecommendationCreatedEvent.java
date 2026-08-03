package com.optimizer.common.event;

import java.time.Instant;

public record RecommendationCreatedEvent(
    Long recommendationId,
    String endpoint,
    String category,
    String proposedAction,
    String parameters,
    double confidenceScore,
    long expectedLatencyReductionMs,
    long estimatedMemorySavingsBytes,
    double estimatedCpuSavingsPercent,
    int riskScore,
    String rollbackComplexity,
    String priority,
    Instant createdAt
) {}
