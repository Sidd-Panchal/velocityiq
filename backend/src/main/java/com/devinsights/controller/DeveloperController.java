package com.devinsights.controller;

import com.devinsights.entity.Developer;
import com.devinsights.service.DeveloperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/developers")
public class DeveloperController {

    @Autowired
    private DeveloperService developerService;

    @GetMapping
    public ResponseEntity<List<Developer>> getAllDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Developer> getDeveloperById(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    @GetMapping("/team/{teamName}")
    public ResponseEntity<List<Developer>> getDevelopersByTeam(@PathVariable String teamName) {
        return ResponseEntity.ok(developerService.getDevelopersByTeam(teamName));
    }
}
