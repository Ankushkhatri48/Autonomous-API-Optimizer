package com.optimizer.analyzer.messaging;

import com.optimizer.analyzer.entity.TrafficMetric;
import com.optimizer.analyzer.repository.TrafficMetricRepository;
import com.optimizer.common.event.TrafficCollectedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TrafficMetricsConsumer {

    private static final Logger log = LoggerFactory.getLogger(TrafficMetricsConsumer.class);

    private final TrafficMetricRepository trafficMetricRepository;

    public TrafficMetricsConsumer(TrafficMetricRepository trafficMetricRepository) {
        this.trafficMetricRepository = trafficMetricRepository;
    }

    @KafkaListener(topics = "${analyzer.input-topic}", groupId = "analyzer-group")
    public void consume(TrafficCollectedEvent event) {
        log.info("Received TrafficCollectedEvent: traceId={}, endpoint={}", event.traceId(), event.endpoint());

        TrafficMetric metric = new TrafficMetric();
        metric.setTraceId(event.traceId());
        metric.setEndpoint(event.endpoint());
        metric.setMethod(event.method());
        metric.setLatencyMs(event.latencyMs());
        metric.setStatusCode(event.statusCode());
        metric.setPayloadSize(event.responseSizeBytes());
        metric.setCpuUsage(event.cpuUsage());
        metric.setMemoryUsage(event.memoryUsage());
        metric.setDbQueriesCount(event.dbQueryCount());
        metric.setDbQueriesDurationMs(event.dbQueryDurationMs());
        metric.setExternalCallsCount(event.externalCallCount());
        metric.setTimestamp(event.timestamp());

        trafficMetricRepository.save(metric);
    }
}
