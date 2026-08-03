package com.optimizer.collector.controller;

import com.optimizer.collector.service.TrafficProducerService;
import com.optimizer.common.event.TrafficCollectedEvent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Random;
import java.util.UUID;

@CrossOrigin
@RestController
@RequestMapping("/api/collector")
public class TrafficCollectorController {

    private final TrafficProducerService trafficProducerService;
    private final Random random = new Random();

    public TrafficCollectorController(TrafficProducerService trafficProducerService) {
        this.trafficProducerService = trafficProducerService;
    }

    @PostMapping("/log")
    public ResponseEntity<Void> logTraffic(@RequestBody TrafficCollectedEvent event) {
        // If timestamp is not provided, populate it
        TrafficCollectedEvent eventToPublish = event;
        if (event.timestamp() == null) {
            eventToPublish = new TrafficCollectedEvent(
                    event.traceId() != null ? event.traceId() : UUID.randomUUID().toString(),
                    event.endpoint(),
                    event.method(),
                    event.latencyMs(),
                    event.statusCode(),
                    event.responseSizeBytes(),
                    event.dbQueryCount(),
                    event.dbQueryDurationMs(),
                    event.externalCallCount(),
                    event.cpuUsage(),
                    event.memoryUsage(),
                    Instant.now()
            );
        }
        trafficProducerService.sendTrafficMetric(eventToPublish);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/simulate")
    public ResponseEntity<String> simulateTraffic(
            @RequestParam(name = "endpoint", defaultValue = "/api/v1/users") String endpoint,
            @RequestParam(name = "method", defaultValue = "GET") String method,
            @RequestParam(name = "count", defaultValue = "10") int count,
            @RequestParam(name = "simulateSlowQuery", defaultValue = "false") boolean simulateSlowQuery,
            @RequestParam(name = "simulateCacheable", defaultValue = "false") boolean simulateCacheable,
            @RequestParam(name = "simulateCompression", defaultValue = "false") boolean simulateCompression,
            @RequestParam(name = "simulateFailedRetry", defaultValue = "false") boolean simulateFailedRetry) {

        for (int i = 0; i < count; i++) {
            long latency = 10 + random.nextInt(40); // default baseline 10-50ms
            int statusCode = 200;
            long responseSize = 1024 + random.nextInt(4096);
            int dbQueryCount = 1;
            long dbQueryDuration = 5 + random.nextInt(15);
            int externalCallCount = 0;

            if (simulateSlowQuery) {
                // simulate N+1 queries or heavy query
                dbQueryCount = 12; 
                dbQueryDuration = 150 + random.nextInt(200);
                latency = dbQueryDuration + 20;
            } else if (simulateCacheable) {
                // high frequency, database intensive but simple
                dbQueryCount = 1;
                dbQueryDuration = 40;
                latency = 50 + random.nextInt(20);
            } else if (simulateCompression) {
                // very large payload size
                responseSize = 250000 + random.nextInt(100000); // ~250KB to 350KB
            } else if (simulateFailedRetry) {
                // external call failures
                externalCallCount = 1;
                statusCode = 503;
                latency = 2000; // timeout duration
            }

            TrafficCollectedEvent event = new TrafficCollectedEvent(
                    UUID.randomUUID().toString(),
                    endpoint,
                    method,
                    latency,
                    statusCode,
                    responseSize,
                    dbQueryCount,
                    dbQueryDuration,
                    externalCallCount,
                    0.25 + random.nextDouble() * 0.1, // CPU
                    0.55 + random.nextDouble() * 0.05, // Memory
                    Instant.now()
            );

            trafficProducerService.sendTrafficMetric(event);
        }

        return ResponseEntity.ok("Successfully simulated " + count + " traffic events for " + endpoint);
    }
}
