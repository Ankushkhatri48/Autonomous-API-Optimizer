package com.optimizer.optimizer.messaging;

import com.optimizer.common.event.MetricsCalculatedEvent;
import com.optimizer.optimizer.service.RecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class MetricsCalculatedConsumer {

    private static final Logger log = LoggerFactory.getLogger(MetricsCalculatedConsumer.class);

    private final RecommendationService recommendationService;

    public MetricsCalculatedConsumer(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @KafkaListener(topics = "${optimizer.input-topic}", groupId = "optimizer-group")
    public void consume(MetricsCalculatedEvent event) {
        log.info("Received MetricsCalculatedEvent: endpoint={}, p95={}ms, errorRate={}", 
                event.endpoint(), event.p95LatencyMs(), event.errorRate());
        
        try {
            recommendationService.processCalculatedMetricsAndEvaluate(event);
        } catch (Exception e) {
            log.error("Failed to process calculated metrics and evaluate recommendations", e);
        }
    }
}
