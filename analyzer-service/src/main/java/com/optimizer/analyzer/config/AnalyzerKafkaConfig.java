package com.optimizer.analyzer.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class AnalyzerKafkaConfig {

    @Value("${analyzer.output-topic}")
    private String outputTopicName;

    @Bean
    public NewTopic metricsCalculatedTopic() {
        return TopicBuilder.name(outputTopicName)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
