package com.optimizer.feedback.messaging;

import com.optimizer.common.event.OptimizationAppliedEvent;
import com.optimizer.feedback.entity.AppliedOptimization;
import com.optimizer.feedback.repository.AppliedOptimizationRepository;
import com.optimizer.feedback.service.FeedbackEvaluationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OptimizationAppliedConsumer {

    private static final Logger log = LoggerFactory.getLogger(OptimizationAppliedConsumer.class);

    private final AppliedOptimizationRepository appliedOptimizationRepository;
    private final FeedbackEvaluationService feedbackEvaluationService;

    public OptimizationAppliedConsumer(
            AppliedOptimizationRepository appliedOptimizationRepository,
            FeedbackEvaluationService feedbackEvaluationService) {
        this.appliedOptimizationRepository = appliedOptimizationRepository;
        this.feedbackEvaluationService = feedbackEvaluationService;
    }

    @KafkaListener(topics = "${feedback.input-topic}", groupId = "feedback-group")
    public void consume(OptimizationAppliedEvent event) {
        log.info("Received OptimizationAppliedEvent: recommendationId={}, endpoint={}, category={}",
                event.recommendationId(), event.endpoint(), event.category());

        AppliedOptimization opt = new AppliedOptimization();
        opt.setRecommendationId(event.recommendationId());
        opt.setEndpoint(event.endpoint());
        opt.setCategory(event.category());
        opt.setAppliedAt(event.appliedAt());
        opt.setAppliedBy(event.appliedBy());
        opt.setStatus("APPLIED");
        opt.setConfigSnapshot(event.configSnapshot());

        AppliedOptimization saved = appliedOptimizationRepository.save(opt);
        log.info("Persisted applied optimization ID {} for evaluation", saved.getId());

        // Trigger measurement window evaluation
        feedbackEvaluationService.scheduleFeedbackEvaluation(saved);
    }
}
