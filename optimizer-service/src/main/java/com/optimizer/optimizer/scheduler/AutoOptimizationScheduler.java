package com.optimizer.optimizer.scheduler;

import com.optimizer.optimizer.entity.Recommendation;
import com.optimizer.optimizer.repository.RecommendationRepository;
import com.optimizer.optimizer.service.OptimizationEngineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.List;

@Configuration
@EnableScheduling
public class AutoOptimizationScheduler {

    private static final Logger log = LoggerFactory.getLogger(AutoOptimizationScheduler.class);

    private final RecommendationRepository recommendationRepository;
    private final OptimizationEngineService optimizationEngineService;

    public AutoOptimizationScheduler(
            RecommendationRepository recommendationRepository,
            OptimizationEngineService optimizationEngineService) {
        this.recommendationRepository = recommendationRepository;
        this.optimizationEngineService = optimizationEngineService;
    }

    // Run every 30 seconds to evaluate auto-apply candidates
    @Scheduled(fixedRate = 30000)
    public void evaluateAutoApplyCandidates() {
        if (!optimizationEngineService.isAutoApplyEnabled()) {
            return;
        }

        log.info("Checking for auto-apply candidates...");

        double minConfidence = optimizationEngineService.getMinConfidenceThreshold();
        long minLatencyReduction = optimizationEngineService.getMinLatencyReductionThresholdMs();

        List<Recommendation> pendingRecommendations = recommendationRepository.findByStatus("PENDING");

        for (Recommendation rec : pendingRecommendations) {
            // Qualify criteria:
            // 1. confidenceScore > minConfidence
            // 2. expectedLatencyReductionMs >= minLatencyReduction
            // 3. rollback available (risk score <= 5, rollback is not complex)
            boolean qualifies = rec.getConfidenceScore() >= minConfidence
                    && rec.getExpectedLatencyReductionMs() >= minLatencyReduction
                    && !"HIGH".equalsIgnoreCase(rec.getRollbackComplexity())
                    && rec.getRiskScore() <= 5;

            if (qualifies) {
                log.info("Auto-applying Recommendation ID {} for {}: Category={} matches qualify thresholds.",
                        rec.getId(), rec.getEndpoint(), rec.getCategory());
                try {
                    optimizationEngineService.applyOptimization(rec.getId(), "AUTO_ENGINE");
                } catch (Exception e) {
                    log.error("Failed to auto-apply recommendation ID " + rec.getId(), e);
                }
            }
        }
    }
}
