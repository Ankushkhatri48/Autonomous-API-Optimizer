package com.optimizer.feedback.repository;

import com.optimizer.feedback.entity.FeedbackHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackHistoryRepository extends JpaRepository<FeedbackHistory, Long> {
    List<FeedbackHistory> findByAppliedOptimizationEndpoint(String endpoint);
}
