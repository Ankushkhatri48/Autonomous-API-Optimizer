package com.optimizer.optimizer.service;

import com.optimizer.common.event.OptimizationAppliedEvent;
import com.optimizer.optimizer.entity.Recommendation;
import com.optimizer.optimizer.entity.SystemConfiguration;
import com.optimizer.optimizer.repository.RecommendationRepository;
import com.optimizer.optimizer.repository.SystemConfigurationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class OptimizationEngineService {

    private static final Logger log = LoggerFactory.getLogger(OptimizationEngineService.class);

    private final RecommendationRepository recommendationRepository;
    private final SystemConfigurationRepository systemConfigurationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String outputTopic;

    private final boolean kafkaEnabled;
    private final String feedbackUrl;
    private final org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();

    public OptimizationEngineService(
            RecommendationRepository recommendationRepository,
            SystemConfigurationRepository systemConfigurationRepository,
            @org.springframework.beans.factory.annotation.Autowired(required = false) KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${optimizer.output-topic-applied:optimizations-applied}") String outputTopic,
            @Value("${spring.kafka.enabled:true}") boolean kafkaEnabled,
            @Value("${optimizer.feedback-service-url:http://localhost:8085}") String feedbackUrl) {
        this.recommendationRepository = recommendationRepository;
        this.systemConfigurationRepository = systemConfigurationRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.outputTopic = outputTopic;
        this.kafkaEnabled = kafkaEnabled;
        this.feedbackUrl = feedbackUrl;
    }

    @Transactional
    public boolean applyOptimization(Long recommendationId, String appliedBy) {
        Optional<Recommendation> recOpt = recommendationRepository.findById(recommendationId);
        if (recOpt.isEmpty()) {
            log.warn("Recommendation ID {} not found", recommendationId);
            return false;
        }

        Recommendation rec = recOpt.get();
        if (!"PENDING".equals(rec.getStatus()) && !"APPROVED".equals(rec.getStatus())) {
            log.warn("Recommendation {} is in status {}, cannot apply", recommendationId, rec.getStatus());
            return false;
        }

        log.info("Applying optimization recommendation {}: Category={}, Action={}", 
                recommendationId, rec.getCategory(), rec.getProposedAction());

        // 1. Simulate applying the configuration action in the actual system
        simulateSystemConfigApplication(rec.getCategory(), rec.getParameters());

        // 2. Update status to APPLIED
        rec.setStatus("APPLIED");
        recommendationRepository.save(rec);

        // 3. Broadcast OptimizationAppliedEvent via Kafka
        OptimizationAppliedEvent event = new OptimizationAppliedEvent(
                recommendationId, // using rec ID as reference
                recommendationId,
                rec.getEndpoint(),
                rec.getCategory(),
                rec.getParameters(),
                appliedBy,
                Instant.now()
        );

        if (kafkaEnabled && kafkaTemplate != null) {
            kafkaTemplate.send(outputTopic, rec.getEndpoint(), event);
            log.info("Broadcasted OptimizationAppliedEvent for recommendation ID {} to topic {}", recommendationId, outputTopic);
        } else {
            log.info("Kafka disabled. Streaming OptimizationAppliedEvent directly to Feedback via REST for ID {}", recommendationId);
            try {
                restTemplate.postForObject(feedbackUrl + "/api/feedback/event/applied", event, Void.class);
            } catch (Exception e) {
                log.error("Failed to deliver applied event to Feedback REST endpoint: {}", e.getMessage());
            }
        }

        return true;
    }

    private void simulateSystemConfigApplication(String category, String jsonParams) {
        log.info("Simulating config adjustment for [{}]: configuration parameters applied: {}", category, jsonParams);
        switch (category) {
            case "CACHE" -> log.info("[SIMULATION] Configured Caffeine/Redis cache region with settings.");
            case "QUERY" -> log.info("[SIMULATION] Modified Hibernate Query Batch size and Join fetching policies.");
            case "COMPRESSION" -> log.info("[SIMULATION] Configured embedded Tomcat servlet GZIP compression filter.");
            case "PAGINATION" -> log.info("[SIMULATION] Enabled cursor-based token evaluation queries on JDBC level.");
            case "CONNECTION_POOL" -> log.info("[SIMULATION] Applied HikariCP dynamic pool limits.");
            case "RETRY" -> log.info("[SIMULATION] Configured Resilience4j retry policy client wrapper.");
            case "RATE_LIMITER" -> log.info("[SIMULATION] Set Token Bucket Bucket4j limiters.");
            default -> log.info("[SIMULATION] Applied general optimization parameter.");
        }
    }

    public boolean isAutoApplyEnabled() {
        return systemConfigurationRepository.findById("auto_apply_enabled")
                .map(config -> Boolean.parseBoolean(config.getConfigValue()))
                .orElse(false);
    }

    public double getMinConfidenceThreshold() {
        return systemConfigurationRepository.findById("min_confidence_threshold")
                .map(config -> Double.parseDouble(config.getConfigValue()))
                .orElse(0.75);
    }

    public long getMinLatencyReductionThresholdMs() {
        return systemConfigurationRepository.findById("min_latency_reduction_threshold_ms")
                .map(config -> Long.parseLong(config.getConfigValue()))
                .orElse(50L);
    }
}
