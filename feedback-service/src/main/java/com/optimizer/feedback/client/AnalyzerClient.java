package com.optimizer.feedback.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class AnalyzerClient {

    private static final Logger log = LoggerFactory.getLogger(AnalyzerClient.class);

    private final RestTemplate restTemplate;
    private final String analyzerUrl;

    public AnalyzerClient(RestTemplate restTemplate, @Value("${feedback.analyzer-service-url}") String analyzerUrl) {
        this.restTemplate = restTemplate;
        this.analyzerUrl = analyzerUrl;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getLatestMetricsForEndpoint(String endpoint) {
        try {
            String url = analyzerUrl + "/api/analyzer/stats";
            log.info("Fetching latest metrics stats from: {}", url);
            List<Map<String, Object>> stats = restTemplate.getForObject(url, List.class);
            if (stats != null) {
                return stats.stream()
                        .filter(s -> endpoint.equals(s.get("endpoint")))
                        .findFirst()
                        .orElse(Collections.emptyMap());
            }
        } catch (Exception e) {
            log.error("Failed to query analyzer stats for endpoint " + endpoint, e);
        }
        return Collections.emptyMap();
    }
}
