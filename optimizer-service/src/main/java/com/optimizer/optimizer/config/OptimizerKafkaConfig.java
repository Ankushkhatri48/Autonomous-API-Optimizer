package com.optimizer.optimizer.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class OptimizerKafkaConfig {

    @Value("${optimizer.output-topic}")
    private String outputTopicName;

    @Value("${optimizer.output-topic-applied:optimizations-applied}")
    private String outputTopicAppliedName;

    @Bean
    public NewTopic recommendationsCreatedTopic() {
        return TopicBuilder.name(outputTopicName)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic optimizationsAppliedTopic() {
        return TopicBuilder.name(outputTopicAppliedName)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
