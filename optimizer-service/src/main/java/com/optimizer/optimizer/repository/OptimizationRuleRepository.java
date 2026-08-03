package com.optimizer.optimizer.repository;

import com.optimizer.optimizer.entity.OptimizationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OptimizationRuleRepository extends JpaRepository<OptimizationRule, Long> {
    List<OptimizationRule> findByCategoryAndStatus(String category, String status);
}
