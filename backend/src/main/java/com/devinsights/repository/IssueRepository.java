package com.devinsights.repository;

import com.devinsights.entity.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {
    List<Issue> findByDeveloperId(Long developerId);
    List<Issue> findByDeveloperIdAndStatus(Long developerId, String status);
}
