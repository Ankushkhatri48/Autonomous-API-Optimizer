package com.optimizer.analyzer.service;

import com.optimizer.analyzer.entity.EndpointStatistic;
import com.optimizer.analyzer.entity.TrafficMetric;
import com.optimizer.analyzer.repository.EndpointStatisticRepository;
import com.optimizer.analyzer.repository.TrafficMetricRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MetricsAnalysisServiceTest {

    private MetricsAnalysisService metricsAnalysisService;

    @Mock private TrafficMetricRepository trafficMetricRepository;
    @Mock private EndpointStatisticRepository endpointStatisticRepository;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        metricsAnalysisService = new MetricsAnalysisService(
                trafficMetricRepository,
                endpointStatisticRepository,
                kafkaTemplate,
                "metrics-calculated",
                true,
                "http://localhost:8084"
        );
    }

    @Test
    void testAnalyzeTrafficMetricsAndCalculateStats() {
        List<TrafficMetric> samples = new ArrayList<>();
        
        // Add 10 latency metrics: 10, 20, 30, 40, 50, 60, 70, 80, 90, 100
        for (int i = 1; i <= 10; i++) {
            TrafficMetric m = new TrafficMetric();
            m.setEndpoint("/api/test");
            m.setMethod("GET");
            m.setLatencyMs(i * 10);
            m.setStatusCode(200);
            m.setPayloadSize(100);
            m.setTimestamp(Instant.now());
            samples.add(m);
        }

        when(trafficMetricRepository.findByTimestampBetween(any(Instant.class), any(Instant.class)))
                .thenReturn(samples);

        metricsAnalysisService.analyzeTrafficMetricsAndCalculateStats(5);

        // Captured statistics
        ArgumentCaptor<EndpointStatistic> captor = ArgumentCaptor.forClass(EndpointStatistic.class);
        verify(endpointStatisticRepository, times(1)).save(captor.capture());

        EndpointStatistic statistic = captor.getValue();
        assertEquals("/api/test", statistic.getEndpoint());
        assertEquals("GET", statistic.getMethod());
        assertEquals(10L, statistic.getTotalRequests());
        assertEquals(100.0, statistic.getP95LatencyMs()); // 95th percentile
        assertEquals(100.0, statistic.getP99LatencyMs()); // 99th percentile
        assertEquals(0.0, statistic.getErrorRate());
        verify(kafkaTemplate, times(1)).send(eq("metrics-calculated"), eq("/api/test"), any());
    }
}
