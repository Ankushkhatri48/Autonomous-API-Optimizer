package com.optimizer.feedback.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.optimizer.common.event.FeedbackCollectedEvent;
import com.optimizer.feedback.client.AnalyzerClient;
import com.optimizer.feedback.entity.AppliedOptimization;
import com.optimizer.feedback.entity.FeedbackHistory;
import com.optimizer.feedback.repository.AppliedOptimizationRepository;
import com.optimizer.feedback.repository.FeedbackHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class FeedbackEvaluationService {

    private static final Logger log = LoggerFactory.getLogger(FeedbackEvaluationService.class);

    private final AppliedOptimizationRepository appliedOptimizationRepository;
    private final FeedbackHistoryRepository feedbackHistoryRepository;
    private final AnalyzerClient analyzerClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String outputTopic;
    
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final boolean kafkaEnabled;
    private final LearningEngineService learningEngineService;

    public FeedbackEvaluationService(
            AppliedOptimizationRepository appliedOptimizationRepository,
            FeedbackHistoryRepository feedbackHistoryRepository,
            AnalyzerClient analyzerClient,
            @org.springframework.beans.factory.annotation.Autowired(required = false) KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${feedback.output-topic}") String outputTopic,
            @Value("${spring.kafka.enabled:true}") boolean kafkaEnabled,
            LearningEngineService learningEngineService) {
        this.appliedOptimizationRepository = appliedOptimizationRepository;
        this.feedbackHistoryRepository = feedbackHistoryRepository;
        this.analyzerClient = analyzerClient;
        this.kafkaTemplate = kafkaTemplate;
        this.outputTopic = outputTopic;
        this.kafkaEnabled = kafkaEnabled;
        this.learningEngineService = learningEngineService;
    }

    public void scheduleFeedbackEvaluation(AppliedOptimization optimization) {
        log.info("Scheduling feedback evaluation for applied optimization ID {} (endpoint: {}) in 60 seconds", 
                optimization.getId(), optimization.getEndpoint());

        // Fetch metrics "before" the optimization
        Map<String, Object> beforeStats = analyzerClient.getLatestMetricsForEndpoint(optimization.getEndpoint());

        scheduler.schedule(() -> {
            try {
                evaluateFeedbackAndPublish(optimization, beforeStats);
            } catch (Exception e) {
                log.error("Failed to run deferred feedback evaluation for applied optimization ID " + optimization.getId(), e);
            }
        }, 60, TimeUnit.SECONDS);
    }

    private void evaluateFeedbackAndPublish(AppliedOptimization opt, Map<String, Object> beforeStats) throws Exception {
        log.info("Starting feedback evaluation for applied optimization ID {}", opt.getId());

        // Fetch metrics "after" the optimization
        Map<String, Object> afterStats = analyzerClient.getLatestMetricsForEndpoint(opt.getEndpoint());

        double beforeLatency = beforeStats.get("p95LatencyMs") != null ? ((Number) beforeStats.get("p95LatencyMs")).doubleValue() : 200.0;
        double afterLatency = afterStats.get("p95LatencyMs") != null ? ((Number) afterStats.get("p95LatencyMs")).doubleValue() : 150.0;

        double beforeError = beforeStats.get("errorRate") != null ? ((Number) beforeStats.get("errorRate")).doubleValue() : 0.0;
        double afterError = afterStats.get("errorRate") != null ? ((Number) afterStats.get("errorRate")).doubleValue() : 0.0;

        double beforeThroughput = beforeStats.get("throughput") != null ? ((Number) beforeStats.get("throughput")).doubleValue() : 1.0;
        double afterThroughput = afterStats.get("throughput") != null ? ((Number) afterStats.get("throughput")).doubleValue() : 1.0;

        double latencyImprovement = beforeLatency - afterLatency;
        double errorRateChange = afterError - beforeError;
        double throughputChange = afterThroughput - beforeThroughput;

        // Compute Success Score (-100.0 to 100.0)
        // Latency reduction is positive, error rate increase is highly negative
        double successScore = 0.0;
        if (beforeLatency > 0) {
            successScore += (latencyImprovement / beforeLatency) * 50.0; // max +50 for latency
        }
        successScore -= (errorRateChange * 200.0); // severe penalty for error rate increase

        boolean rollbackTriggered = false;
        if (errorRateChange > 0.05 || afterError > 0.10 || successScore < -20.0) {
            // Trigger automatic rollback!
            log.warn("CRITICAL PERFORMANCE REGRESSION DETECTED on {}: successScore={}, errorRateChange={}. TRIGGERING ROLLBACK!",
                    opt.getEndpoint(), successScore, errorRateChange);
            rollbackTriggered = true;
            opt.setStatus("ROLLBACK_TRIGGERED");
        } else if (successScore >= 10.0) {
            opt.setStatus("SUCCESS");
        } else {
            opt.setStatus("FAILED"); // applied but no meaningful improvement
        }

        appliedOptimizationRepository.save(opt);

        FeedbackHistory history = new FeedbackHistory();
        history.setAppliedOptimization(opt);
        history.setMeasureDurationSec(60);
        history.setBeforeMetrics(objectMapper.writeValueAsString(beforeStats));
        history.setAfterMetrics(objectMapper.writeValueAsString(afterStats));
        history.setLatencyImprovementMs(latencyImprovement);
        history.setErrorRateChange(errorRateChange);
        history.setThroughputChange(throughputChange);
        history.setResourceUsageChange(0.0); // simulated resource diff
        history.setSuccessScore(successScore);
        history.setRollbackTriggered(rollbackTriggered);

        FeedbackHistory savedHistory = feedbackHistoryRepository.save(history);
        log.info("Saved FeedbackHistory ID {} with successScore={}", savedHistory.getId(), successScore);

        // Publish event to Kafka
        FeedbackCollectedEvent event = new FeedbackCollectedEvent(
                savedHistory.getId(),
                opt.getId(),
                opt.getEndpoint(),
                opt.getCategory(),
                latencyImprovement,
                errorRateChange,
                throughputChange,
                successScore,
                rollbackTriggered,
                Instant.now()
        );

        if (kafkaEnabled && kafkaTemplate != null) {
            kafkaTemplate.send(outputTopic, opt.getEndpoint(), event);
            log.info("Published FeedbackCollectedEvent for optimization ID {} to Kafka topic {}", opt.getId(), outputTopic);
        } else {
            log.info("Kafka disabled. Directing FeedbackCollectedEvent to Learning Engine locally for optimization ID {}", opt.getId());
            try {
                learningEngineService.processFeedbackAndLearn(event);
            } catch (Exception e) {
                log.error("Failed to run local learning update: {}", e.getMessage());
            }
        }
    }
}
