package com.optimizer.feedback.repository;

import com.optimizer.feedback.entity.LearningHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LearningHistoryRepository extends JpaRepository<LearningHistory, Long> {
    Optional<LearningHistory> findByCategoryAndEndpoint(String category, String endpoint);
}
