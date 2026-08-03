package com.optimizer.feedback.service;

import com.optimizer.common.event.FeedbackCollectedEvent;
import com.optimizer.common.event.LearningUpdatedEvent;
import com.optimizer.feedback.entity.LearningHistory;
import com.optimizer.feedback.repository.LearningHistoryRepository;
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
public class LearningEngineService {

    private static final Logger log = LoggerFactory.getLogger(LearningEngineService.class);

    private final LearningHistoryRepository learningHistoryRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String outputTopic;

    private static final double LEARNING_RATE = 0.05;
    private static final double DEFAULT_INITIAL_CONFIDENCE = 0.80;

    private final boolean kafkaEnabled;

    public LearningEngineService(
            LearningHistoryRepository learningHistoryRepository,
            @org.springframework.beans.factory.annotation.Autowired(required = false) KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${feedback.output-topic-learning:learning-updated}") String outputTopic,
            @Value("${spring.kafka.enabled:true}") boolean kafkaEnabled) {
        this.learningHistoryRepository = learningHistoryRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.outputTopic = outputTopic;
        this.kafkaEnabled = kafkaEnabled;
    }

    @Transactional
    public void processFeedbackAndLearn(FeedbackCollectedEvent event) {
        log.info("Learning engine processing feedback for {}: Category={}, successScore={}", 
                event.endpoint(), event.category(), event.successScore());

        // 1. Fetch current confidence from learning history or use default initial confidence
        Optional<LearningHistory> currentOpt = learningHistoryRepository.findByCategoryAndEndpoint(event.category(), event.endpoint());
        
        double oldConfidence = DEFAULT_INITIAL_CONFIDENCE;
        LearningHistory learning;

        if (currentOpt.isPresent()) {
            learning = currentOpt.get();
            oldConfidence = learning.getUpdatedConfidenceScore();
        } else {
            learning = new LearningHistory();
            learning.setEndpoint(event.endpoint());
            learning.setCategory(event.category());
        }

        // 2. Explainable Learning Algorithm: Weighted Historical Scoring
        // Adjust confidence score using successScore scaled by learning rate.
        // successScore is in range [-100, 100], so map it to [-1.0, 1.0]
        double scoreNormalized = event.successScore() / 100.0;
        double adjustment = scoreNormalized * LEARNING_RATE;

        // Severe penalty if rollback was triggered
        if (event.rollbackTriggered()) {
            adjustment = -0.20; // drop confidence by 20% immediately
        }

        double newConfidence = oldConfidence + adjustment;
        // Clip new confidence between 0.10 and 1.00
        newConfidence = Math.max(0.10, Math.min(1.00, newConfidence));

        learning.setFeedbackScore(event.successScore());
        learning.setAdjustmentFactor(adjustment);
        learning.setUpdatedConfidenceScore(newConfidence);

        LearningHistory saved = learningHistoryRepository.save(learning);
        log.info("Learning model updated for {}/{}: Old Confidence={}, New Confidence={}", 
                event.endpoint(), event.category(), oldConfidence, newConfidence);

        // 3. Broadcast LearningUpdatedEvent to Kafka topic learning-updated
        LearningUpdatedEvent learningEvent = new LearningUpdatedEvent(
                saved.getCategory(),
                saved.getEndpoint(),
                saved.getFeedbackScore(),
                saved.getAdjustmentFactor(),
                saved.getUpdatedConfidenceScore(),
                Instant.now()
        );

        if (kafkaEnabled && kafkaTemplate != null) {
            kafkaTemplate.send(outputTopic, saved.getEndpoint(), learningEvent);
            log.info("Broadcasted LearningUpdatedEvent to Kafka topic: {}", outputTopic);
        } else {
            log.info("Kafka disabled. Persisted learning updates locally without Kafka broadcast: {}", saved.getId());
        }
    }

    public double getLearnedConfidence(String endpoint, String category) {
        return learningHistoryRepository.findByCategoryAndEndpoint(category, endpoint)
                .map(LearningHistory::getUpdatedConfidenceScore)
                .orElse(DEFAULT_INITIAL_CONFIDENCE);
    }

    public List<LearningHistory> getLearningHistory() {
        return learningHistoryRepository.findAll();
    }
}
