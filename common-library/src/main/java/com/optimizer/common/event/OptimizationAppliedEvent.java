package com.optimizer.common.event;

import java.time.Instant;

public record OptimizationAppliedEvent(
    Long appliedOptimizationId,
    Long recommendationId,
    String endpoint,
    String category,
    String configSnapshot,
    String appliedBy,
    Instant appliedAt
) {}
