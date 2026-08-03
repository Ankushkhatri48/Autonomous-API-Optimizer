package com.optimizer.analyzer.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "traffic_metrics")
public class TrafficMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trace_id", nullable = false, length = 100)
    private String traceId;

    @Column(nullable = false, length = 255)
    private String endpoint;

    @Column(nullable = false, length = 10)
    private String method;

    @Column(name = "latency_ms", nullable = false)
    private long latencyMs;

    @Column(name = "status_code", nullable = false)
    private int statusCode;

    @Column(name = "payload_size", nullable = false)
    private long payloadSize;

    @Column(name = "cpu_usage")
    private Double cpuUsage;

    @Column(name = "memory_usage")
    private Double memoryUsage;

    @Column(name = "db_queries_count")
    private Integer dbQueriesCount;

    @Column(name = "db_queries_duration_ms")
    private Long dbQueriesDurationMs;

    @Column(name = "external_calls_count")
    private Integer externalCallsCount;

    @Column(nullable = false)
    private Instant timestamp;

    public TrafficMetric() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public long getLatencyMs() {
        return latencyMs;
    }

    public void setLatencyMs(long latencyMs) {
        this.latencyMs = latencyMs;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public long getPayloadSize() {
        return payloadSize;
    }

    public void setPayloadSize(long payloadSize) {
        this.payloadSize = payloadSize;
    }

    public Double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(Double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public Double getMemoryUsage() {
        return memoryUsage;
    }

    public void setMemoryUsage(Double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }

    public Integer getDbQueriesCount() {
        return dbQueriesCount;
    }

    public void setDbQueriesCount(Integer dbQueriesCount) {
        this.dbQueriesCount = dbQueriesCount;
    }

    public Long getDbQueriesDurationMs() {
        return dbQueriesDurationMs;
    }

    public void setDbQueriesDurationMs(Long dbQueriesDurationMs) {
        this.dbQueriesDurationMs = dbQueriesDurationMs;
    }

    public Integer getExternalCallsCount() {
        return externalCallsCount;
    }

    public void setExternalCallsCount(Integer externalCallsCount) {
        this.externalCallsCount = externalCallsCount;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
