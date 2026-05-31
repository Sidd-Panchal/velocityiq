package com.devinsights.repository;

import com.devinsights.entity.AIInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AIInsightRepository extends JpaRepository<AIInsight, Long> {
    List<AIInsight> findByDeveloperId(Long developerId);
    Optional<AIInsight> findFirstByDeveloperIdOrderByCreatedAtDesc(Long developerId);
}
