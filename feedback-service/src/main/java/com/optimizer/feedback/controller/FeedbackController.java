package com.optimizer.feedback.controller;

import com.optimizer.feedback.entity.AppliedOptimization;
import com.optimizer.feedback.entity.FeedbackHistory;
import com.optimizer.feedback.repository.AppliedOptimizationRepository;
import com.optimizer.feedback.repository.FeedbackHistoryRepository;
import com.optimizer.feedback.service.LearningEngineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final AppliedOptimizationRepository appliedOptimizationRepository;
    private final FeedbackHistoryRepository feedbackHistoryRepository;
    private final LearningEngineService learningEngineService;
    private final com.optimizer.feedback.messaging.OptimizationAppliedConsumer optimizationAppliedConsumer;

    public FeedbackController(
            AppliedOptimizationRepository appliedOptimizationRepository,
            FeedbackHistoryRepository feedbackHistoryRepository,
            LearningEngineService learningEngineService,
            com.optimizer.feedback.messaging.OptimizationAppliedConsumer optimizationAppliedConsumer) {
        this.appliedOptimizationRepository = appliedOptimizationRepository;
        this.feedbackHistoryRepository = feedbackHistoryRepository;
        this.learningEngineService = learningEngineService;
        this.optimizationAppliedConsumer = optimizationAppliedConsumer;
    }

    @GetMapping("/applied")
    public ResponseEntity<List<AppliedOptimization>> getAppliedOptimizations(
            @RequestParam(name = "status", required = false) String status) {
        if (status != null) {
            return ResponseEntity.ok(appliedOptimizationRepository.findByStatus(status));
        }
        return ResponseEntity.ok(appliedOptimizationRepository.findAll());
    }
 
    @GetMapping("/history")
    public ResponseEntity<List<FeedbackHistory>> getFeedbackHistory(
            @RequestParam(name = "endpoint", required = false) String endpoint) {
        if (endpoint != null) {
            return ResponseEntity.ok(feedbackHistoryRepository.findByAppliedOptimizationEndpoint(endpoint));
        }
        return ResponseEntity.ok(feedbackHistoryRepository.findAll());
    }
 
    @GetMapping("/learning")
    public ResponseEntity<List<com.optimizer.feedback.entity.LearningHistory>> getLearningHistory() {
        return ResponseEntity.ok(learningEngineService.getLearningHistory());
    }
 
    @GetMapping("/learning/score")
    public ResponseEntity<Double> getLearnedConfidence(
            @RequestParam(name = "endpoint") String endpoint,
            @RequestParam(name = "category") String category) {
        return ResponseEntity.ok(learningEngineService.getLearnedConfidence(endpoint, category));
    }

    @PostMapping("/event/applied")
    public ResponseEntity<Void> receiveAppliedEvent(@RequestBody com.optimizer.common.event.OptimizationAppliedEvent event) {
        optimizationAppliedConsumer.consume(event);
        return ResponseEntity.ok().build();
    }
}
