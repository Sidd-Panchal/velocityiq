package com.devinsights.repository;

import com.devinsights.entity.ProductionBug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductionBugRepository extends JpaRepository<ProductionBug, Long> {
    List<ProductionBug> findByDeveloperId(Long developerId);
}
