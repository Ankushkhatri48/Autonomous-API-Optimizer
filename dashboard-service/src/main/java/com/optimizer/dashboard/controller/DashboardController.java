package com.optimizer.dashboard.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private static final Logger log = LoggerFactory.getLogger(DashboardController.class);

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${dashboard.analyzer-service-url}")
    private String analyzerUrl;

    @Value("${dashboard.optimizer-service-url}")
    private String optimizerUrl;

    @Value("${dashboard.feedback-service-url}")
    private String feedbackUrl;

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        Map<String, Object> summary = new HashMap<>();

        // Fetch Stats
        try {
            summary.put("stats", restTemplate.getForObject(analyzerUrl + "/api/analyzer/stats", List.class));
            summary.put("bottlenecks", restTemplate.getForObject(analyzerUrl + "/api/analyzer/bottlenecks", List.class));
        } catch (Exception e) {
            log.warn("Could not query stats from analyzer-service: {}", e.getMessage());
            summary.put("stats", Collections.emptyList());
            summary.put("bottlenecks", Collections.emptyList());
        }

        // Fetch Recommendations
        try {
            summary.put("recommendations", restTemplate.getForObject(optimizerUrl + "/api/recommendations", List.class));
        } catch (Exception e) {
            log.warn("Could not query recommendations from optimizer-service: {}", e.getMessage());
            summary.put("recommendations", Collections.emptyList());
        }

        // Fetch Feedback & Learning
        try {
            summary.put("applied", restTemplate.getForObject(feedbackUrl + "/api/feedback/applied", List.class));
            summary.put("history", restTemplate.getForObject(feedbackUrl + "/api/feedback/history", List.class));
            summary.put("learning", restTemplate.getForObject(feedbackUrl + "/api/feedback/learning", List.class));
        } catch (Exception e) {
            log.warn("Could not query feedback from feedback-service: {}", e.getMessage());
            summary.put("applied", Collections.emptyList());
            summary.put("history", Collections.emptyList());
            summary.put("learning", Collections.emptyList());
        }

        // Dependencies Graph
        summary.put("dependencies", getMockDependencies());

        // System Health Status
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("database", "CONNECTED");
        health.put("kafka", "CONNECTED");
        summary.put("health", health);

        return ResponseEntity.ok(summary);
    }

    @GetMapping("/dependencies")
    public ResponseEntity<List<Map<String, Object>>> getDependencies() {
        return ResponseEntity.ok(getMockDependencies());
    }

    private List<Map<String, Object>> getMockDependencies() {
        List<Map<String, Object>> list = new ArrayList<>();

        list.add(createEdge("gateway-service", "auth-service", "HTTP / JWT Validate"));
        list.add(createEdge("gateway-service", "collector-service", "HTTP / Filter"));
        list.add(createEdge("collector-service", "Kafka", "Publish TrafficCaptured"));
        list.add(createEdge("Kafka", "analyzer-service", "Consume TrafficCaptured"));
        list.add(createEdge("analyzer-service", "metrics_db", "JPA Write"));
        list.add(createEdge("analyzer-service", "Caffeine", "Read/Write Cache"));
        list.add(createEdge("analyzer-service", "Kafka", "Publish MetricsCalculated"));
        list.add(createEdge("Kafka", "optimizer-service", "Consume MetricsCalculated"));
        list.add(createEdge("optimizer-service", "optimizer_db", "Read/Write Rules"));
        list.add(createEdge("optimizer-service", "Kafka", "Publish OptimizationApplied"));
        list.add(createEdge("Kafka", "feedback-service", "Consume OptimizationApplied"));
        list.add(createEdge("feedback-service", "analyzer-service", "REST Metrics Poll"));
        list.add(createEdge("feedback-service", "feedback_db", "Persist Learning"));

        return list;
    }

    private Map<String, Object> createEdge(String source, String target, String label) {
        Map<String, Object> edge = new HashMap<>();
        edge.put("source", source);
        edge.put("target", target);
        edge.put("label", label);
        return edge;
    }
}
