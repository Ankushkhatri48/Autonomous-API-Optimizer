package com.optimizer.collector.service;

import com.optimizer.common.event.TrafficCollectedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Service
public class TrafficProducerService {

    private static final Logger log = LoggerFactory.getLogger(TrafficProducerService.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topicName;
    private final boolean kafkaEnabled;
    private final String analyzerUrl;
    private final RestTemplate restTemplate = new RestTemplate();

    public TrafficProducerService(
            @Autowired(required = false) KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${collector.topic-name}") String topicName,
            @Value("${spring.kafka.enabled:true}") boolean kafkaEnabled,
            @Value("${collector.analyzer-service-url:http://localhost:8083}") String analyzerUrl) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
        this.kafkaEnabled = kafkaEnabled;
        this.analyzerUrl = analyzerUrl;
    }

    public void sendTrafficMetric(TrafficCollectedEvent event) {
        if (kafkaEnabled && kafkaTemplate != null) {
            String key = event.endpoint() != null ? event.endpoint() : UUID.randomUUID().toString();
            log.info("Publishing traffic metric to Kafka topic {}: Key={}, Endpoint={}, Latency={}ms", 
                    topicName, key, event.endpoint(), event.latencyMs());
            kafkaTemplate.send(topicName, key, event);
        } else {
            log.info("Kafka disabled. Streaming traffic metric directly to Analyzer via REST: Endpoint={}, Latency={}ms", 
                    event.endpoint(), event.latencyMs());
            try {
                restTemplate.postForObject(analyzerUrl + "/api/analyzer/event/traffic", event, Void.class);
            } catch (Exception e) {
                log.error("Failed to deliver traffic event to Analyzer REST endpoint: {}", e.getMessage());
            }
        }
    }
}
