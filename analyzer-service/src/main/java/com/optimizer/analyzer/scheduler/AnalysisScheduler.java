package com.optimizer.analyzer.scheduler;

import com.optimizer.analyzer.service.MetricsAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class AnalysisScheduler {

    private static final Logger log = LoggerFactory.getLogger(AnalysisScheduler.class);

    private final MetricsAnalysisService metricsAnalysisService;

    public AnalysisScheduler(MetricsAnalysisService metricsAnalysisService) {
        this.metricsAnalysisService = metricsAnalysisService;
    }

    // Run every 60 seconds to analyze last 5 minutes of data
    @Scheduled(fixedRate = 60000)
    public void runAnalysis() {
        log.info("Triggering scheduled metrics analysis...");
        try {
            metricsAnalysisService.analyzeTrafficMetricsAndCalculateStats(5);
        } catch (Exception e) {
            log.error("Error occurred during scheduled metrics analysis", e);
        }
    }
}
