CREATE TABLE traffic_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trace_id VARCHAR(100) NOT NULL,
    endpoint VARCHAR(255) NOT NULL,
    method VARCHAR(10) NOT NULL,
    latency_ms BIGINT NOT NULL,
    status_code INTEGER NOT NULL,
    payload_size BIGINT NOT NULL,
    cpu_usage DOUBLE,
    memory_usage DOUBLE,
    db_queries_count INTEGER,
    db_queries_duration_ms BIGINT,
    external_calls_count INTEGER,
    timestamp TIMESTAMP NOT NULL
);

CREATE TABLE endpoint_statistics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    endpoint VARCHAR(255) NOT NULL,
    method VARCHAR(10) NOT NULL,
    total_requests BIGINT DEFAULT 0,
    p95_latency_ms DOUBLE DEFAULT 0.0,
    p99_latency_ms DOUBLE DEFAULT 0.0,
    error_rate DOUBLE DEFAULT 0.0,
    throughput DOUBLE DEFAULT 0.0,
    avg_payload_size DOUBLE DEFAULT 0.0,
    window_start TIMESTAMP NOT NULL,
    window_end TIMESTAMP NOT NULL,
    CONSTRAINT unique_endpoint_method_window UNIQUE (endpoint, method, window_start, window_end)
);

CREATE INDEX idx_traffic_metrics_endpoint ON traffic_metrics(endpoint);
CREATE INDEX idx_traffic_metrics_timestamp ON traffic_metrics(timestamp);
CREATE INDEX idx_endpoint_statistics_window ON endpoint_statistics(window_start, window_end);
