package com.optimizer.optimizer.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "recommendations")
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String endpoint;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(name = "proposed_action", nullable = false, length = 255)
    private String proposedAction;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String parameters; // JSON representation of configuration

    @Column(name = "confidence_score", nullable = false)
    private double confidenceScore;

    @Column(name = "expected_latency_reduction_ms")
    private long expectedLatencyReductionMs;

    @Column(name = "estimated_memory_savings_bytes")
    private long estimatedMemorySavingsBytes;

    @Column(name = "estimated_cpu_savings_percent")
    private double estimatedCpuSavingsPercent;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Column(name = "rollback_complexity", nullable = false, length = 50)
    private String rollbackComplexity;

    @Column(nullable = false, length = 20)
    private String priority;

    @Column(nullable = false, length = 20)
    private String status = "PENDING"; // PENDING, APPLIED, REJECTED, EXPIRED

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Recommendation() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getProposedAction() {
        return proposedAction;
    }

    public void setProposedAction(String proposedAction) {
        this.proposedAction = proposedAction;
    }

    public String getParameters() {
        return parameters;
    }

    public void setParameters(String parameters) {
        this.parameters = parameters;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public long getExpectedLatencyReductionMs() {
        return expectedLatencyReductionMs;
    }

    public void setExpectedLatencyReductionMs(long expectedLatencyReductionMs) {
        this.expectedLatencyReductionMs = expectedLatencyReductionMs;
    }

    public long getEstimatedMemorySavingsBytes() {
        return estimatedMemorySavingsBytes;
    }

    public void setEstimatedMemorySavingsBytes(long estimatedMemorySavingsBytes) {
        this.estimatedMemorySavingsBytes = estimatedMemorySavingsBytes;
    }

    public double getEstimatedCpuSavingsPercent() {
        return estimatedCpuSavingsPercent;
    }

    public void setEstimatedCpuSavingsPercent(double estimatedCpuSavingsPercent) {
        this.estimatedCpuSavingsPercent = estimatedCpuSavingsPercent;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public String getRollbackComplexity() {
        return rollbackComplexity;
    }

    public void setRollbackComplexity(String rollbackComplexity) {
        this.rollbackComplexity = rollbackComplexity;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
