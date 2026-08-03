CREATE TABLE applied_optimizations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recommendation_id BIGINT NOT NULL,
    endpoint VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    applied_by VARCHAR(100) NOT NULL,
    status VARCHAR(50) DEFAULT 'APPLIED',
    config_snapshot TEXT NOT NULL -- JSON string representation
);

CREATE TABLE feedback_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    applied_optimization_id BIGINT,
    measure_duration_sec INTEGER NOT NULL,
    before_metrics TEXT NOT NULL, -- JSON string
    after_metrics TEXT NOT NULL,  -- JSON string
    latency_improvement_ms DOUBLE DEFAULT 0.0,
    error_rate_change DOUBLE DEFAULT 0.0,
    throughput_change DOUBLE DEFAULT 0.0,
    resource_usage_change DOUBLE DEFAULT 0.0,
    success_score DOUBLE DEFAULT 0.0,
    rollback_triggered BOOLEAN DEFAULT FALSE,
    measured_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (applied_optimization_id) REFERENCES applied_optimizations(id) ON DELETE CASCADE
);

CREATE TABLE learning_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(50) NOT NULL,
    endpoint VARCHAR(255) NOT NULL,
    feedback_score DOUBLE NOT NULL,
    adjustment_factor DOUBLE NOT NULL,
    updated_confidence_score DOUBLE NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_applied_optimizations_rec ON applied_optimizations(recommendation_id);
CREATE INDEX idx_feedback_history_opt ON feedback_history(applied_optimization_id);
CREATE INDEX idx_learning_history_key ON learning_history(category, endpoint);
