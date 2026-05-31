package com.devinsights.metrics;

import com.devinsights.dto.DeveloperMetricsDTO;
import com.devinsights.entity.Deployment;
import com.devinsights.entity.Issue;
import com.devinsights.entity.PullRequest;
import com.devinsights.entity.ProductionBug;
import com.devinsights.repository.DeploymentRepository;
import com.devinsights.repository.IssueRepository;
import com.devinsights.repository.PullRequestRepository;
import com.devinsights.repository.ProductionBugRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MetricsEngineTest {

    @Mock
    private IssueRepository issueRepository;

    @Mock
    private PullRequestRepository pullRequestRepository;

    @Mock
    private DeploymentRepository deploymentRepository;

    @Mock
    private ProductionBugRepository productionBugRepository;

    @InjectMocks
    private MetricsEngine metricsEngine;

    private Long devId = 1L;
    private String devName = "Test Developer";
    private LocalDateTime baseTime;

    @BeforeEach
    public void setup() {
        baseTime = LocalDateTime.now();
    }

    @Test
    public void testCalculateMetrics_Success() {
        // Mock Completed Issues (Cycle time: 2 days)
        Issue issue1 = Issue.builder()
                .id(101L)
                .title("Issue 1")
                .developerId(devId)
                .status("COMPLETED")
                .createdDate(baseTime.minusDays(5))
                .inProgressDate(baseTime.minusDays(4))
                .completedDate(baseTime.minusDays(2))
                .build();

        Issue issue2 = Issue.builder()
                .id(102L)
                .title("Issue 2")
                .developerId(devId)
                .status("COMPLETED")
                .createdDate(baseTime.minusDays(6))
                .inProgressDate(baseTime.minusDays(5))
                .completedDate(baseTime.minusDays(3))
                .build();

        // Active issue (should not be counted for cycle time)
        Issue issueActive = Issue.builder()
                .id(103L)
                .title("Active Issue")
                .developerId(devId)
                .status("IN_PROGRESS")
                .createdDate(baseTime.minusDays(1))
                .inProgressDate(baseTime.minusHours(4))
                .completedDate(null)
                .build();

        // Mock Pull Requests (Lead time: Opened 5 days ago, Merged 4 days ago)
        PullRequest pr1 = PullRequest.builder()
                .id(201L)
                .developerId(devId)
                .title("PR 1")
                .openedDate(baseTime.minusDays(5))
                .mergedDate(baseTime.minusDays(4))
                .build();

        // Mock Deployments (Success deployment 3 days ago)
        Deployment dep = Deployment.builder()
                .id(301L)
                .deploymentDate(baseTime.minusDays(3))
                .status("SUCCESS")
                .build();

        // Mock Production Bugs (1 bug)
        ProductionBug bug = ProductionBug.builder()
                .id(401L)
                .developerId(devId)
                .issueId(101L)
                .title("Bug 1")
                .reportedDate(baseTime.minusDays(1))
                .build();

        when(issueRepository.findByDeveloperId(devId)).thenReturn(List.of(issue1, issue2, issueActive));
        when(pullRequestRepository.findByDeveloperId(devId)).thenReturn(List.of(pr1));
        when(deploymentRepository.findByStatus("SUCCESS")).thenReturn(List.of(dep));
        when(productionBugRepository.findByDeveloperId(devId)).thenReturn(List.of(bug));

        // Perform calculation
        DeveloperMetricsDTO metrics = metricsEngine.calculateMetrics(devId, devName);

        // Verification
        assertNotNull(metrics);
        assertEquals(devId, metrics.getDeveloperId());
        assertEquals(devName, metrics.getDeveloperName());
        
        // Cycle Time: 2 days average
        assertEquals(2.0, metrics.getCycleTimeDays(), 0.1);

        // Lead Time: PR opened 5 days ago, deployment 3 days ago -> Lead time: 2 days
        assertEquals(2.0, metrics.getLeadTimeDays(), 0.1);

        // Bug Rate: 1 bug / 2 completed issues -> 50.0%
        assertEquals(50.0, metrics.getBugRatePercent(), 0.1);

        // PR merged within 30 days -> 1.0
        assertEquals(1.0, metrics.getPrThroughputPerMonth());

        // Deployment within 30 days -> 1.0
        assertEquals(1.0, metrics.getDeploymentFrequencyPerMonth());

        // Health score should be correctly calculated
        assertTrue(metrics.getHealthScore() >= 0 && metrics.getHealthScore() <= 100);
    }
}
