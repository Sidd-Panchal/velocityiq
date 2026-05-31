package com.devinsights.repository;

import com.devinsights.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByDeveloperId(Long developerId);
    List<Recommendation> findByDeveloperIdAndStatus(Long developerId, String status);
}
