package com.optimizer.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrafficCollectedEvent {
    private String traceId;
    private String endpoint;
    private String method;
    private long latencyMs;
    private int statusCode;
    private long responseSizeBytes;
    private int dbQueryCount;
    private long dbQueryDurationMs;
    private int externalCallCount;
    private double cpuUsage;
    private double memoryUsage;
    private Instant timestamp;
}
