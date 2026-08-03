package com.optimizer.optimizer.service;

import com.optimizer.common.event.MetricsCalculatedEvent;
import com.optimizer.common.event.RecommendationCreatedEvent;
import com.optimizer.optimizer.entity.Recommendation;
import com.optimizer.optimizer.repository.RecommendationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class RecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);

    private final RecommendationRepository recommendationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String outputTopic;

    private final boolean kafkaEnabled;

    public RecommendationService(
            RecommendationRepository recommendationRepository,
            @org.springframework.beans.factory.annotation.Autowired(required = false) KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${optimizer.output-topic}") String outputTopic,
            @Value("${spring.kafka.enabled:true}") boolean kafkaEnabled) {
        this.recommendationRepository = recommendationRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.outputTopic = outputTopic;
        this.kafkaEnabled = kafkaEnabled;
    }

    @Transactional
    public void processCalculatedMetricsAndEvaluate(MetricsCalculatedEvent event) {
        log.info("Evaluating optimization rules for endpoint: {} (method: {})", event.endpoint(), event.method());

        // Check if a pending recommendation already exists for this endpoint and category to prevent duplicates
        // Let's implement evaluations:

        // 1. Cache Placement Optimizer
        // Trigger: p95 latency > 100ms, throughput > 5 req/sec, and avg payload size is moderate.
        if (event.throughput() > 5.0 && event.p95LatencyMs() > 100 && !existsPending(event.endpoint(), "CACHE")) {
            Recommendation rec = new Recommendation();
            rec.setEndpoint(event.endpoint());
            rec.setCategory("CACHE");
            rec.setProposedAction("Implement Caffeine/Redis Caching");
            rec.setParameters("{\"type\":\"REDIS\",\"ttl_seconds\":300,\"cache_name\":\"" + event.endpoint().replaceAll("[^a-zA-Z0-9]", "_") + "_cache\"}");
            rec.setConfidenceScore(0.85);
            rec.setExpectedLatencyReductionMs((long) (event.p95LatencyMs() * 0.70));
            rec.setEstimatedMemorySavingsBytes(0); // Caching uses more RAM, but saves DB connection memory
            rec.setEstimatedCpuSavingsPercent(15.0);
            rec.setRiskScore(2);
            rec.setRollbackComplexity("LOW");
            rec.setPriority("HIGH");
            saveAndPublish(rec);
        }

        // 2. Query Optimization (N+1, Duplicate SQL)
        // Note: For query optimization, downstream analyzer usually adds detail to calculated event.
        // Let's check latency and assume heavy SQL if p95 > 300ms.
        if (event.p95LatencyMs() > 300 && !existsPending(event.endpoint(), "QUERY")) {
            Recommendation rec = new Recommendation();
            rec.setEndpoint(event.endpoint());
            rec.setCategory("QUERY");
            rec.setProposedAction("Optimize Database Queries (Batching / Join Fetch)");
            rec.setParameters("{\"batch_size\":100,\"join_fetch_attributes\":[\"status\",\"details\"]}");
            rec.setConfidenceScore(0.80);
            rec.setExpectedLatencyReductionMs((long) (event.p95LatencyMs() * 0.50));
            rec.setEstimatedMemorySavingsBytes(102400); // 100KB heap allocation reduction
            rec.setEstimatedCpuSavingsPercent(10.0);
            rec.setRiskScore(4);
            rec.setRollbackComplexity("MEDIUM");
            rec.setPriority("HIGH");
            saveAndPublish(rec);
        }

        // 3. Compression Optimization
        // Trigger: average payload size > 100KB
        if (event.avgPayloadSize() > 102400 && !existsPending(event.endpoint(), "COMPRESSION")) {
            Recommendation rec = new Recommendation();
            rec.setEndpoint(event.endpoint());
            rec.setCategory("COMPRESSION");
            rec.setProposedAction("Enable Gzip/Brotli Compression");
            rec.setParameters("{\"algorithm\":\"gzip\",\"minimum_payload_threshold_bytes\":2048}");
            rec.setConfidenceScore(0.95);
            rec.setExpectedLatencyReductionMs((long) (event.p95LatencyMs() * 0.10)); // Latency reduction is low, mostly bandwidth
            rec.setEstimatedMemorySavingsBytes(0);
            rec.setEstimatedCpuSavingsPercent(-2.0); // Slight CPU overhead for compression
            rec.setRiskScore(1);
            rec.setRollbackComplexity("LOW");
            rec.setPriority("MEDIUM");
            saveAndPublish(rec);
        }

        // 4. Pagination Optimizer
        // Trigger: average payload size > 250KB and total request volume is high
        if (event.avgPayloadSize() > 256000 && !existsPending(event.endpoint(), "PAGINATION")) {
            Recommendation rec = new Recommendation();
            rec.setEndpoint(event.endpoint());
            rec.setCategory("PAGINATION");
            rec.setProposedAction("Apply Cursor Pagination");
            rec.setParameters("{\"pagination_type\":\"CURSOR\",\"default_page_size\":20,\"max_page_size\":100}");
            rec.setConfidenceScore(0.90);
            rec.setExpectedLatencyReductionMs((long) (event.p95LatencyMs() * 0.40));
            rec.setEstimatedMemorySavingsBytes(524288); // ~500KB per response memory allocation
            rec.setEstimatedCpuSavingsPercent(12.0);
            rec.setRiskScore(5);
            rec.setRollbackComplexity("HIGH");
            rec.setPriority("CRITICAL");
            saveAndPublish(rec);
        }

        // 5. Connection Pool Optimizer
        // Trigger: latency > 500ms and errorRate > 0.02
        if (event.p95LatencyMs() > 500 && event.errorRate() > 0.02 && !existsPending(event.endpoint(), "CONNECTION_POOL")) {
            Recommendation rec = new Recommendation();
            rec.setEndpoint(event.endpoint());
            rec.setCategory("CONNECTION_POOL");
            rec.setProposedAction("Optimize Connection Pool Size");
            rec.setParameters("{\"hikari\":{\"maximum-pool-size\":20,\"minimum-idle\":10,\"connection-timeout-ms\":30000}}");
            rec.setConfidenceScore(0.75);
            rec.setExpectedLatencyReductionMs(150);
            rec.setEstimatedMemorySavingsBytes(0);
            rec.setEstimatedCpuSavingsPercent(5.0);
            rec.setRiskScore(3);
            rec.setRollbackComplexity("LOW");
            rec.setPriority("HIGH");
            saveAndPublish(rec);
        }

        // 6. Retry Policy Optimizer
        // Trigger: error rate > 0.05
        if (event.errorRate() > 0.05 && !existsPending(event.endpoint(), "RETRY")) {
            Recommendation rec = new Recommendation();
            rec.setEndpoint(event.endpoint());
            rec.setCategory("RETRY");
            rec.setProposedAction("Apply Exponential Backoff Retry Policy");
            rec.setParameters("{\"max_attempts\":3,\"initial_interval_ms\":1000,\"multiplier\":2.0}");
            rec.setConfidenceScore(0.85);
            rec.setExpectedLatencyReductionMs(0); // Retry increases latency but increases success rate
            rec.setEstimatedMemorySavingsBytes(0);
            rec.setEstimatedCpuSavingsPercent(0.0);
            rec.setRiskScore(3);
            rec.setRollbackComplexity("LOW");
            rec.setPriority("MEDIUM");
            saveAndPublish(rec);
        }

        // 7. Rate Limiter Optimizer
        // Trigger: throughput > 50 req/sec (abuse detection)
        if (event.throughput() > 50.0 && !existsPending(event.endpoint(), "RATE_LIMITER")) {
            Recommendation rec = new Recommendation();
            rec.setEndpoint(event.endpoint());
            rec.setCategory("RATE_LIMITER");
            rec.setProposedAction("Enable Token Bucket Rate Limiting");
            rec.setParameters("{\"capacity\":100,\"refill_tokens\":50,\"refill_period_seconds\":1}");
            rec.setConfidenceScore(0.90);
            rec.setExpectedLatencyReductionMs(0);
            rec.setEstimatedMemorySavingsBytes(20480);
            rec.setEstimatedCpuSavingsPercent(10.0);
            rec.setRiskScore(2);
            rec.setRollbackComplexity("LOW");
            rec.setPriority("HIGH");
            saveAndPublish(rec);
        }
    }

    private boolean existsPending(String endpoint, String category) {
        return !recommendationRepository.findByEndpointAndStatus(endpoint, "PENDING").stream()
                .filter(r -> r.getCategory().equals(category))
                .toList()
                .isEmpty();
    }

    private void saveAndPublish(Recommendation rec) {
        Recommendation saved = recommendationRepository.save(rec);
        log.info("Saved recommendation: ID={}, Category={}, Endpoint={}", saved.getId(), saved.getCategory(), saved.getEndpoint());

        RecommendationCreatedEvent event = new RecommendationCreatedEvent(
                saved.getId(),
                saved.getEndpoint(),
                saved.getCategory(),
                saved.getProposedAction(),
                saved.getParameters(),
                saved.getConfidenceScore(),
                saved.getExpectedLatencyReductionMs(),
                saved.getEstimatedMemorySavingsBytes(),
                saved.getEstimatedCpuSavingsPercent(),
                saved.getRiskScore(),
                saved.getRollbackComplexity(),
                saved.getPriority(),
                saved.getCreatedAt()
        );

        if (kafkaEnabled && kafkaTemplate != null) {
            kafkaTemplate.send(outputTopic, saved.getEndpoint(), event);
            log.info("Broadcasted RecommendationCreatedEvent to Kafka topic: {}", outputTopic);
        } else {
            log.info("Kafka disabled. Persisted recommendation locally without Kafka broadcast: {}", saved.getId());
        }
    }

    public List<Recommendation> getRecommendationsByStatus(String status) {
        return recommendationRepository.findByStatus(status);
    }

    @Transactional
    public Optional<Recommendation> updateStatus(Long id, String status) {
        return recommendationRepository.findById(id).map(rec -> {
            rec.setStatus(status);
            return recommendationRepository.save(rec);
        });
    }
}
