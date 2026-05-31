package com.devinsights.controller;

import com.devinsights.dto.DeveloperDashboardDTO;
import com.devinsights.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/{developerId}")
    public ResponseEntity<DeveloperDashboardDTO> getDashboardData(@PathVariable Long developerId) {
        return ResponseEntity.ok(dashboardService.getDashboardData(developerId));
    }
}
