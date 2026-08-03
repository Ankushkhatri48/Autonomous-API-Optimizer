package com.optimizer.feedback.messaging;

import com.optimizer.common.event.FeedbackCollectedEvent;
import com.optimizer.feedback.service.LearningEngineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class FeedbackCollectedConsumer {

    private static final Logger log = LoggerFactory.getLogger(FeedbackCollectedConsumer.class);

    private final LearningEngineService learningEngineService;

    public FeedbackCollectedConsumer(LearningEngineService learningEngineService) {
        this.learningEngineService = learningEngineService;
    }

    @KafkaListener(topics = "${feedback.output-topic}", groupId = "feedback-group")
    public void consume(FeedbackCollectedEvent event) {
        log.info("Received FeedbackCollectedEvent: endpoint={}, category={}, successScore={}",
                event.endpoint(), event.category(), event.successScore());

        try {
            learningEngineService.processFeedbackAndLearn(event);
        } catch (Exception e) {
            log.error("Failed to process feedback in learning engine", e);
        }
    }
}
