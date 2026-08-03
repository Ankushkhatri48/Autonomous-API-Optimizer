package com.optimizer.optimizer.controller;

import com.optimizer.optimizer.entity.Recommendation;
import com.optimizer.optimizer.service.RecommendationService;
import com.optimizer.optimizer.service.OptimizationEngineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final OptimizationEngineService optimizationEngineService;

    public RecommendationController(
            RecommendationService recommendationService,
            OptimizationEngineService optimizationEngineService) {
        this.recommendationService = recommendationService;
        this.optimizationEngineService = optimizationEngineService;
    }

    @GetMapping
    public ResponseEntity<List<Recommendation>> getRecommendations(
            @RequestParam(name = "status", defaultValue = "PENDING") String status) {
        return ResponseEntity.ok(recommendationService.getRecommendationsByStatus(status));
    }
 
    @PostMapping("/{id}/approve")
    public ResponseEntity<Recommendation> approveRecommendation(@PathVariable(name = "id") Long id) {
        return recommendationService.updateStatus(id, "APPROVED")
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
 
    @PostMapping("/{id}/reject")
    public ResponseEntity<Recommendation> rejectRecommendation(@PathVariable(name = "id") Long id) {
        return recommendationService.updateStatus(id, "REJECTED")
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
 
    @PostMapping("/{id}/apply")
    public ResponseEntity<String> applyRecommendation(
            @PathVariable(name = "id") Long id,
            @RequestParam(name = "appliedBy", defaultValue = "ADMIN_USER") String appliedBy) {
        boolean success = optimizationEngineService.applyOptimization(id, appliedBy);
        if (success) {
            return ResponseEntity.ok("Recommendation applied successfully.");
        }
        return ResponseEntity.badRequest().body("Failed to apply recommendation (either not found or in invalid state).");
    }
}
