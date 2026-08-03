package com.optimizer.common.event;

import java.time.Instant;

public record LearningUpdatedEvent(
    String category,
    String endpoint,
    double feedbackScore,
    double adjustmentFactor,
    double updatedConfidenceScore,
    Instant updatedAt
) {}
