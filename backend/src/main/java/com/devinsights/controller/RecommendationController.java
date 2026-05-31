package com.devinsights.controller;

import com.devinsights.entity.Recommendation;
import com.devinsights.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping("/{developerId}")
    public ResponseEntity<List<Recommendation>> getRecommendationsForDeveloper(@PathVariable Long developerId) {
        return ResponseEntity.ok(recommendationService.getRecommendationsForDeveloper(developerId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Recommendation> updateRecommendationStatus(
            @PathVariable Long id, 
            @RequestParam String status) {
        return ResponseEntity.ok(recommendationService.updateRecommendationStatus(id, status));
    }
}
