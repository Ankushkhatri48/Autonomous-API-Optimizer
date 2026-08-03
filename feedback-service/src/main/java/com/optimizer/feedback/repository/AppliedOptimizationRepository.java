package com.optimizer.feedback.repository;

import com.optimizer.feedback.entity.AppliedOptimization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppliedOptimizationRepository extends JpaRepository<AppliedOptimization, Long> {
    List<AppliedOptimization> findByEndpoint(String endpoint);
    List<AppliedOptimization> findByStatus(String status);
}
