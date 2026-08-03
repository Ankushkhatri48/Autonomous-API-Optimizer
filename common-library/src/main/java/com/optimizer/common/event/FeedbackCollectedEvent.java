package com.optimizer.common.event;

import java.time.Instant;

public record FeedbackCollectedEvent(
    Long feedbackId,
    Long appliedOptimizationId,
    String endpoint,
    String category,
    double latencyImprovementMs,
    double errorRateChange,
    double throughputChange,
    double successScore,
    boolean rollbackTriggered,
    Instant measuredAt
) {}
