package com.optimizer.optimizer.controller;

import com.optimizer.common.event.MetricsCalculatedEvent;
import com.optimizer.optimizer.messaging.MetricsCalculatedConsumer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/optimizer")
public class OptimizerEventController {

    private final MetricsCalculatedConsumer metricsCalculatedConsumer;

    public OptimizerEventController(MetricsCalculatedConsumer metricsCalculatedConsumer) {
        this.metricsCalculatedConsumer = metricsCalculatedConsumer;
    }

    @PostMapping("/event/metrics")
    public ResponseEntity<Void> receiveMetricsEvent(@RequestBody MetricsCalculatedEvent event) {
        metricsCalculatedConsumer.consume(event);
        return ResponseEntity.ok().build();
    }
}
