package com.optimizer.analyzer.service;

import com.optimizer.analyzer.entity.EndpointStatistic;
import com.optimizer.analyzer.entity.TrafficMetric;
import com.optimizer.analyzer.repository.EndpointStatisticRepository;
import com.optimizer.analyzer.repository.TrafficMetricRepository;
import com.optimizer.common.event.MetricsCalculatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MetricsAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(MetricsAnalysisService.class);

    private final TrafficMetricRepository trafficMetricRepository;
    private final EndpointStatisticRepository endpointStatisticRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String outputTopic;

    private final boolean kafkaEnabled;
    private final String optimizerUrl;
    private final org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();

    public MetricsAnalysisService(
            TrafficMetricRepository trafficMetricRepository,
            EndpointStatisticRepository endpointStatisticRepository,
            @org.springframework.beans.factory.annotation.Autowired(required = false) KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${analyzer.output-topic}") String outputTopic,
            @Value("${spring.kafka.enabled:true}") boolean kafkaEnabled,
            @Value("${analyzer.optimizer-service-url:http://localhost:8084}") String optimizerUrl) {
        this.trafficMetricRepository = trafficMetricRepository;
        this.endpointStatisticRepository = endpointStatisticRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.outputTopic = outputTopic;
        this.kafkaEnabled = kafkaEnabled;
        this.optimizerUrl = optimizerUrl;
    }

    @Transactional
    @CacheEvict(value = {"endpointStats", "bottlenecks"}, allEntries = true)
    public void analyzeTrafficMetricsAndCalculateStats(int windowMinutes) {
        Instant now = Instant.now();
        Instant windowStart = now.minus(windowMinutes, ChronoUnit.MINUTES);

        log.info("Starting rolling window metrics analysis from {} to {}", windowStart, now);

        List<TrafficMetric> metrics = trafficMetricRepository.findByTimestampBetween(windowStart, now);
        if (metrics.isEmpty()) {
            log.info("No traffic metrics recorded in the last {} minutes.", windowMinutes);
            return;
        }

        // Group by endpoint and method
        Map<String, List<TrafficMetric>> groupedMetrics = metrics.stream()
                .collect(Collectors.groupingBy(m -> m.getEndpoint() + "#" + m.getMethod()));

        double durationSeconds = windowMinutes * 60.0;

        for (Map.Entry<String, List<TrafficMetric>> entry : groupedMetrics.entrySet()) {
            String[] keyParts = entry.getKey().split("#");
            String endpoint = keyParts[0];
            String method = keyParts[1];
            List<TrafficMetric> endpointMetrics = entry.getValue();

            long totalRequests = endpointMetrics.size();
            long errorCount = endpointMetrics.stream().filter(m -> m.getStatusCode() >= 400).count();
            double errorRate = (double) errorCount / totalRequests;
            double throughput = (double) totalRequests / durationSeconds;

            double avgPayloadSize = endpointMetrics.stream().mapToLong(TrafficMetric::getPayloadSize).average().orElse(0.0);

            List<Long> latencies = endpointMetrics.stream()
                    .map(TrafficMetric::getLatencyMs)
                    .sorted()
                    .collect(Collectors.toList());

            double p95 = calculatePercentile(latencies, 95);
            double p99 = calculatePercentile(latencies, 99);

            EndpointStatistic stats = new EndpointStatistic();
            stats.setEndpoint(endpoint);
            stats.setMethod(method);
            stats.setTotalRequests(totalRequests);
            stats.setP95LatencyMs(p95);
            stats.setP99LatencyMs(p99);
            stats.setErrorRate(errorRate);
            stats.setThroughput(throughput);
            stats.setAvgPayloadSize(avgPayloadSize);
            stats.setWindowStart(windowStart);
            stats.setWindowEnd(now);

            endpointStatisticRepository.save(stats);

            // Publish MetricsCalculatedEvent
            MetricsCalculatedEvent event = new MetricsCalculatedEvent(
                    endpoint, method, totalRequests, p95, p99, errorRate, throughput, avgPayloadSize, windowStart, now
            );
            if (kafkaEnabled && kafkaTemplate != null) {
                kafkaTemplate.send(outputTopic, endpoint, event);
                log.info("Published MetricsCalculatedEvent to Kafka for {}", endpoint);
            } else {
                log.info("Kafka disabled. Streaming MetricsCalculatedEvent directly to Optimizer via REST for {}", endpoint);
                try {
                    restTemplate.postForObject(optimizerUrl + "/api/optimizer/event/metrics", event, Void.class);
                } catch (Exception e) {
                    log.error("Failed to deliver metrics event to Optimizer REST endpoint: {}", e.getMessage());
                }
            }
        }
    }

    @Cacheable(value = "bottlenecks")
    public List<Map<String, Object>> getRankedBottlenecks() {
        List<EndpointStatistic> latestStats = endpointStatisticRepository.findLatestStatistics();
        
        List<Map<String, Object>> bottlenecks = new ArrayList<>();

        for (EndpointStatistic stat : latestStats) {
            double score = 0.0;
            List<String> reasons = new ArrayList<>();

            // 1. Latency Bottleneck
            if (stat.getP95LatencyMs() > 500) {
                score += (stat.getP95LatencyMs() / 500.0) * 1.5;
                reasons.add("High P95 Latency: " + String.format("%.2f", stat.getP95LatencyMs()) + "ms");
            }

            // 2. Error Rate Bottleneck
            if (stat.getErrorRate() > 0.05) {
                score += (stat.getErrorRate() / 0.05) * 2.0;
                reasons.add("Elevated Error Rate: " + String.format("%.2f", stat.getErrorRate() * 100) + "%");
            }

            // 3. Payload Size Bottleneck
            if (stat.getAvgPayloadSize() > 102400) { // >100KB
                score += (stat.getAvgPayloadSize() / 102400.0) * 1.0;
                reasons.add("Large Payload Size: " + String.format("%.2f", stat.getAvgPayloadSize() / 1024.0) + "KB");
            }

            // 4. Heavy database metrics
            // We fetch the latest traffic metrics to assess N+1 query patterns or query duration
            Instant start = stat.getWindowStart();
            Instant end = stat.getWindowEnd();
            List<TrafficMetric> samples = trafficMetricRepository.findByEndpointAndTimestampBetween(stat.getEndpoint(), start, end);
            
            double avgDbQueries = samples.stream()
                    .mapToInt(m -> m.getDbQueriesCount() != null ? m.getDbQueriesCount() : 0)
                    .average().orElse(0.0);
            
            double avgDbDuration = samples.stream()
                    .mapToLong(m -> m.getDbQueriesDurationMs() != null ? m.getDbQueriesDurationMs() : 0)
                    .average().orElse(0.0);

            if (avgDbQueries > 5) {
                score += (avgDbQueries / 5.0) * 1.5;
                reasons.add("Suspected N+1 Queries: Avg " + String.format("%.1f", avgDbQueries) + " queries/request");
            }
            if (avgDbDuration > 200) {
                score += (avgDbDuration / 200.0) * 1.2;
                reasons.add("Slow Database Access: Avg " + String.format("%.1f", avgDbDuration) + "ms");
            }

            if (score > 0) {
                Map<String, Object> bottleneck = new HashMap<>();
                bottleneck.put("endpoint", stat.getEndpoint());
                bottleneck.put("method", stat.getMethod());
                bottleneck.put("score", score);
                bottleneck.put("reasons", reasons);
                bottleneck.put("p95Latency", stat.getP95LatencyMs());
                bottleneck.put("errorRate", stat.getErrorRate());
                bottlenecks.add(bottleneck);
            }
        }

        bottlenecks.sort((b1, b2) -> Double.compare((double) b2.get("score"), (double) b1.get("score")));
        return bottlenecks;
    }

    @Cacheable(value = "endpointStats")
    public List<EndpointStatistic> getLatestStats() {
        return endpointStatisticRepository.findLatestStatistics();
    }

    private double calculatePercentile(List<Long> values, double percentile) {
        if (values.isEmpty()) return 0.0;
        int index = (int) Math.ceil(percentile / 100.0 * values.size()) - 1;
        return values.get(Math.max(0, index));
    }
}
