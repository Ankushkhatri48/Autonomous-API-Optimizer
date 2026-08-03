package com.optimizer.analyzer.controller;

import com.optimizer.analyzer.entity.EndpointStatistic;
import com.optimizer.analyzer.service.MetricsAnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analyzer")
public class AnalyzerController {

    private final MetricsAnalysisService metricsAnalysisService;
    private final com.optimizer.analyzer.messaging.TrafficMetricsConsumer trafficMetricsConsumer;

    public AnalyzerController(
            MetricsAnalysisService metricsAnalysisService,
            com.optimizer.analyzer.messaging.TrafficMetricsConsumer trafficMetricsConsumer) {
        this.metricsAnalysisService = metricsAnalysisService;
        this.trafficMetricsConsumer = trafficMetricsConsumer;
    }

    @GetMapping("/stats")
    public ResponseEntity<List<EndpointStatistic>> getLatestStats() {
        return ResponseEntity.ok(metricsAnalysisService.getLatestStats());
    }

    @GetMapping("/bottlenecks")
    public ResponseEntity<List<Map<String, Object>>> getBottlenecks() {
        return ResponseEntity.ok(metricsAnalysisService.getRankedBottlenecks());
    }

    @PostMapping("/trigger")
    public ResponseEntity<String> triggerAnalysis(@RequestParam(name = "windowMinutes", defaultValue = "5") int windowMinutes) {
        metricsAnalysisService.analyzeTrafficMetricsAndCalculateStats(windowMinutes);
        return ResponseEntity.ok("Analysis triggered successfully for " + windowMinutes + " minutes window.");
    }

    @PostMapping("/event/traffic")
    public ResponseEntity<Void> receiveTrafficEvent(@RequestBody com.optimizer.common.event.TrafficCollectedEvent event) {
        trafficMetricsConsumer.consume(event);
        return ResponseEntity.ok().build();
    }
}
