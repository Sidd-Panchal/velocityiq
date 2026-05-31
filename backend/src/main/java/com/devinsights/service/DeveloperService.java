package com.devinsights.service;

import com.devinsights.entity.Developer;
import com.devinsights.repository.DeveloperRepository;
import com.devinsights.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DeveloperService {

    @Autowired
    private DeveloperRepository developerRepository;

    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    public Developer getDeveloperById(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));
    }

    public List<Developer> getDevelopersByTeam(String team) {
        return developerRepository.findByTeam(team);
    }
}
