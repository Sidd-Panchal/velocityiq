package com.devinsights.service;

import com.devinsights.entity.Recommendation;
import com.devinsights.repository.RecommendationRepository;
import com.devinsights.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RecommendationService {

    @Autowired
    private RecommendationRepository recommendationRepository;

    public List<Recommendation> getRecommendationsForDeveloper(Long developerId) {
        return recommendationRepository.findByDeveloperId(developerId);
    }

    public List<Recommendation> getPendingRecommendationsForDeveloper(Long developerId) {
        return recommendationRepository.findByDeveloperIdAndStatus(developerId, "PENDING");
    }

    @Transactional
    public Recommendation updateRecommendationStatus(Long id, String status) {
        Recommendation recommendation = recommendationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation not found with id: " + id));
        
        String cleanStatus = status.toUpperCase();
        if (List.of("PENDING", "IN_PROGRESS", "RESOLVED").contains(cleanStatus)) {
            recommendation.setStatus(cleanStatus);
            return recommendationRepository.save(recommendation);
        } else {
            throw new IllegalArgumentException("Invalid status. Must be PENDING, IN_PROGRESS, or RESOLVED.");
        }
    }
}
