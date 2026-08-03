CREATE TABLE optimization_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_name VARCHAR(100) UNIQUE NOT NULL,
    category VARCHAR(50) NOT NULL,
    trigger_condition TEXT NOT NULL,
    configuration_template TEXT NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE'
);

CREATE TABLE recommendations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    endpoint VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    proposed_action VARCHAR(255) NOT NULL,
    parameters TEXT NOT NULL, -- JSON string representation
    confidence_score DOUBLE NOT NULL,
    expected_latency_reduction_ms BIGINT DEFAULT 0,
    estimated_memory_savings_bytes BIGINT DEFAULT 0,
    estimated_cpu_savings_percent DOUBLE DEFAULT 0.0,
    risk_score INTEGER NOT NULL,
    rollback_complexity VARCHAR(50) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE system_configuration (
    config_key VARCHAR(100) PRIMARY KEY,
    config_value VARCHAR(255) NOT NULL,
    description VARCHAR(255)
);

CREATE INDEX idx_recommendations_endpoint ON recommendations(endpoint);
CREATE INDEX idx_recommendations_status ON recommendations(status);

-- Seed System Config & Rules
INSERT INTO system_configuration (config_key, config_value, description) VALUES
('auto_apply_enabled', 'false', 'Enable or disable automatic application of recommendations'),
('min_confidence_threshold', '0.75', 'Minimum confidence score required for auto-apply'),
('min_latency_reduction_threshold_ms', '50', 'Minimum estimated latency reduction for auto-apply');

INSERT INTO optimization_rules (rule_name, category, trigger_condition, configuration_template, status) VALUES
('high_frequency_read_cache', 'CACHE', 'throughput > 10 req/s && error_rate < 0.01 && avg_db_queries > 1', '{"type":"REDIS","ttl_seconds":300,"cache_name":"%s_cache"}', 'ACTIVE'),
('slow_query_batching', 'QUERY', 'avg_db_queries > 5 && latency_ms > 200', '{"batch_size":100}', 'ACTIVE'),
('large_payload_compression', 'COMPRESSION', 'avg_payload_size > 102400', '{"algorithm":"gzip","min_size":10240}', 'ACTIVE');
