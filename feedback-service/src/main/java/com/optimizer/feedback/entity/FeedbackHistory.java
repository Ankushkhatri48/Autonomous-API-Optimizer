package com.optimizer.feedback.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "feedback_history")
public class FeedbackHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "applied_optimization_id", nullable = false)
    private AppliedOptimization appliedOptimization;

    @Column(name = "measure_duration_sec", nullable = false)
    private int measureDurationSec;

    @Column(name = "before_metrics", nullable = false, columnDefinition = "TEXT")
    private String beforeMetrics; // JSON representation of stats before

    @Column(name = "after_metrics", nullable = false, columnDefinition = "TEXT")
    private String afterMetrics;   // JSON representation of stats after

    @Column(name = "latency_improvement_ms")
    private double latencyImprovementMs;

    @Column(name = "error_rate_change")
    private double errorRateChange;

    @Column(name = "throughput_change")
    private double throughputChange;

    @Column(name = "resource_usage_change")
    private double resourceUsageChange;

    @Column(name = "success_score")
    private double successScore;

    @Column(name = "rollback_triggered")
    private boolean rollbackTriggered = false;

    @Column(name = "measured_at", nullable = false)
    private Instant measuredAt;

    @PrePersist
    protected void onCreate() {
        this.measuredAt = Instant.now();
    }

    public FeedbackHistory() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AppliedOptimization getAppliedOptimization() {
        return appliedOptimization;
    }

    public void setAppliedOptimization(AppliedOptimization appliedOptimization) {
        this.appliedOptimization = appliedOptimization;
    }

    public int getMeasureDurationSec() {
        return measureDurationSec;
    }

    public void setMeasureDurationSec(int measureDurationSec) {
        this.measureDurationSec = measureDurationSec;
    }

    public String getBeforeMetrics() {
        return beforeMetrics;
    }

    public void setBeforeMetrics(String beforeMetrics) {
        this.beforeMetrics = beforeMetrics;
    }

    public String getAfterMetrics() {
        return afterMetrics;
    }

    public void setAfterMetrics(String afterMetrics) {
        this.afterMetrics = afterMetrics;
    }

    public double getLatencyImprovementMs() {
        return latencyImprovementMs;
    }

    public void setLatencyImprovementMs(double latencyImprovementMs) {
        this.latencyImprovementMs = latencyImprovementMs;
    }

    public double getErrorRateChange() {
        return errorRateChange;
    }

    public void setErrorRateChange(double errorRateChange) {
        this.errorRateChange = errorRateChange;
    }

    public double getThroughputChange() {
        return throughputChange;
    }

    public void setThroughputChange(double throughputChange) {
        this.throughputChange = throughputChange;
    }

    public double getResourceUsageChange() {
        return resourceUsageChange;
    }

    public void setResourceUsageChange(double resourceUsageChange) {
        this.resourceUsageChange = resourceUsageChange;
    }

    public double getSuccessScore() {
        return successScore;
    }

    public void setSuccessScore(double successScore) {
        this.successScore = successScore;
    }

    public boolean isRollbackTriggered() {
        return rollbackTriggered;
    }

    public void setRollbackTriggered(boolean rollbackTriggered) {
        this.rollbackTriggered = rollbackTriggered;
    }

    public Instant getMeasuredAt() {
        return measuredAt;
    }

    public void setMeasuredAt(Instant measuredAt) {
        this.measuredAt = measuredAt;
    }
}
