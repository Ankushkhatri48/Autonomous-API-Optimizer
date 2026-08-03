package com.optimizer.analyzer.repository;

import com.optimizer.analyzer.entity.EndpointStatistic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EndpointStatisticRepository extends JpaRepository<EndpointStatistic, Long> {
    
    @Query("SELECT e FROM EndpointStatistic e WHERE e.windowEnd = (SELECT MAX(e2.windowEnd) FROM EndpointStatistic e2)")
    List<EndpointStatistic> findLatestStatistics();
    
    List<EndpointStatistic> findByEndpoint(String endpoint);
}
