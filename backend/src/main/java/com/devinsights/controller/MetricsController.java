package com.devinsights.controller;

import com.devinsights.dto.DeveloperMetricsDTO;
import com.devinsights.entity.Developer;
import com.devinsights.metrics.MetricsEngine;
import com.devinsights.service.DeveloperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    @Autowired
    private MetricsEngine metricsEngine;

    @Autowired
    private DeveloperService developerService;

    @GetMapping("/{developerId}")
    public ResponseEntity<DeveloperMetricsDTO> getDeveloperMetrics(@PathVariable Long developerId) {
        Developer developer = developerService.getDeveloperById(developerId);
        DeveloperMetricsDTO metrics = metricsEngine.calculateMetrics(developerId, developer.getName());
        return ResponseEntity.ok(metrics);
    }
}
