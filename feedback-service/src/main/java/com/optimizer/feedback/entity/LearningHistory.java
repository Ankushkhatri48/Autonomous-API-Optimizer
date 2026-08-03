package com.optimizer.feedback.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "learning_history")
public class LearningHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false, length = 255)
    private String endpoint;

    @Column(name = "feedback_score", nullable = false)
    private double feedbackScore;

    @Column(name = "adjustment_factor", nullable = false)
    private double adjustmentFactor;

    @Column(name = "updated_confidence_score", nullable = false)
    private double updatedConfidenceScore;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = Instant.now();
    }

    public LearningHistory() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public double getFeedbackScore() {
        return feedbackScore;
    }

    public void setFeedbackScore(double feedbackScore) {
        this.feedbackScore = feedbackScore;
    }

    public double getAdjustmentFactor() {
        return adjustmentFactor;
    }

    public void setAdjustmentFactor(double adjustmentFactor) {
        this.adjustmentFactor = adjustmentFactor;
    }

    public double getUpdatedConfidenceScore() {
        return updatedConfidenceScore;
    }

    public void setUpdatedConfidenceScore(double updatedConfidenceScore) {
        this.updatedConfidenceScore = updatedConfidenceScore;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
