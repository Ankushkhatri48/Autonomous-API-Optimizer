package com.optimizer.feedback.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.web.client.RestTemplate;

@Configuration
public class FeedbackKafkaConfig {

    @Value("${feedback.output-topic}")
    private String outputTopicName;

    @Value("${feedback.output-topic-learning:learning-updated}")
    private String outputTopicLearningName;

    @Bean
    public NewTopic feedbackCollectedTopic() {
        return TopicBuilder.name(outputTopicName)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic learningUpdatedTopic() {
        return TopicBuilder.name(outputTopicLearningName)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
