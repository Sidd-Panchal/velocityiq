package com.devinsights.service;

import com.devinsights.ai.AIService;
import com.devinsights.dto.*;
import com.devinsights.entity.*;
import com.devinsights.repository.*;
import com.devinsights.metrics.MetricsEngine;
import com.devinsights.rules.RuleEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class DashboardServiceTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private IssueRepository issueRepository;

    @Mock
    private PullRequestRepository pullRequestRepository;

    @Mock
    private ProductionBugRepository productionBugRepository;

    @Mock
    private AIInsightRepository aiInsightRepository;

    @Mock
    private MetricsEngine metricsEngine;

    @Mock
    private RuleEngine ruleEngine;

    @Mock
    private AIService aiService;

    @InjectMocks
    private DashboardService dashboardService;

    private Developer developer;
    private DeveloperMetricsDTO metrics;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);

        developer = Developer.builder()
                .id(1L)
                .name("Alice")
                .email("alice@example.com")
                .team("Alpha Team")
                .role("Developer")
                .createdAt(LocalDateTime.now())
                .build();

        metrics = DeveloperMetricsDTO.builder()
                .developerId(1L)
                .developerName("Alice")
                .leadTimeDays(2.0)
                .cycleTimeDays(3.0)
                .bugRatePercent(5.0)
                .deploymentFrequencyPerMonth(10.0)
                .prThroughputPerMonth(10.0)
                .healthScore(90.0)
                .build();
    }

    @Test
    public void testGetDashboardData_Success() {
        when(developerRepository.findById(1L)).thenReturn(Optional.of(developer));
        when(metricsEngine.calculateMetrics(eq(1L), anyString())).thenReturn(metrics);
        when(ruleEngine.runRules(any(DeveloperMetricsDTO.class))).thenReturn(new ArrayList<>());
        
        AIInsight mockInsight = AIInsight.builder()
                .developerId(1L)
                .summary("Great performer")
                .priority("LOW")
                .createdAt(LocalDateTime.now())
                .build();
        when(aiInsightRepository.findFirstByDeveloperIdOrderByCreatedAtDesc(1L)).thenReturn(Optional.of(mockInsight));
        
        when(issueRepository.findByDeveloperId(1L)).thenReturn(new ArrayList<>());
        when(pullRequestRepository.findByDeveloperId(1L)).thenReturn(new ArrayList<>());
        when(productionBugRepository.findByDeveloperId(1L)).thenReturn(new ArrayList<>());

        DeveloperDashboardDTO dashboard = dashboardService.getDashboardData(1L);

        assertNotNull(dashboard);
        assertEquals("Alice", dashboard.getDeveloperName());
        assertEquals("Alpha Team", dashboard.getDeveloperTeam());
        assertEquals(90.0, dashboard.getMetrics().getHealthScore());
        verify(developerRepository, times(1)).findById(1L);
    }
}
