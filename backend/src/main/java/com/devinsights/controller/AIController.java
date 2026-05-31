package com.devinsights.controller;

import com.devinsights.entity.AIInsight;
import com.devinsights.dto.DeveloperMetricsDTO;
import com.devinsights.entity.Developer;
import com.devinsights.service.DeveloperService;
import com.devinsights.metrics.MetricsEngine;
import com.devinsights.ai.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    @Autowired
    private AIService aiService;

    @Autowired
    private DeveloperService developerService;

    @Autowired
    private MetricsEngine metricsEngine;

    @PostMapping("/analyze")
    public ResponseEntity<AIInsight> analyzeDeveloper(@RequestBody Map<String, Long> payload) {
        Long developerId = payload.get("developerId");
        if (developerId == null) {
            throw new IllegalArgumentException("developerId is required in request body");
        }
        Developer developer = developerService.getDeveloperById(developerId);
        DeveloperMetricsDTO metrics = metricsEngine.calculateMetrics(developerId, developer.getName());
        
        AIInsight insight = aiService.generateInsight(metrics, "Forced metrics re-evaluation trigger.");
        return ResponseEntity.ok(insight);
    }
}
