package com.optimizer.analyzer.repository;

import com.optimizer.analyzer.entity.TrafficMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface TrafficMetricRepository extends JpaRepository<TrafficMetric, Long> {
    List<TrafficMetric> findByTimestampBetween(Instant start, Instant end);
    List<TrafficMetric> findByEndpointAndTimestampBetween(String endpoint, Instant start, Instant end);
}
