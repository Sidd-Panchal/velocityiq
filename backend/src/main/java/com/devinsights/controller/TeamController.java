package com.devinsights.controller;

import com.devinsights.dto.TeamSummaryDTO;
import com.devinsights.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/team")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @GetMapping("/summary")
    public ResponseEntity<TeamSummaryDTO> getTeamSummary(@RequestParam(required = false) String teamName) {
        return ResponseEntity.ok(teamService.getTeamSummary(teamName));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getTeamHealth(@RequestParam(required = false) String teamName) {
        TeamSummaryDTO summary = teamService.getTeamSummary(teamName);
        Map<String, Object> response = new HashMap<>();
        response.put("teamName", summary.getTeamName());
        response.put("healthScore", summary.getTeamHealthScore());
        response.put("developers", summary.getDevelopers());
        response.put("healthTrends", summary.getHealthTrends());
        return ResponseEntity.ok(response);
    }
}
