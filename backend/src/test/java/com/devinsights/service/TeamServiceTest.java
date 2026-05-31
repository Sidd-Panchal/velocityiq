package com.devinsights.service;

import com.devinsights.dto.*;
import com.devinsights.entity.*;
import com.devinsights.repository.*;
import com.devinsights.metrics.MetricsEngine;
import com.devinsights.ai.OpenRouterClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class TeamServiceTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private DeploymentRepository deploymentRepository;

    @Mock
    private MetricsEngine metricsEngine;

    @Mock
    private OpenRouterClient openRouterClient;

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private TeamService teamService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(teamService, "apiKey", "test-api-key");
    }

    @Test
    public void testGetTeamSummary_Success() {
        Developer dev1 = Developer.builder().id(1L).name("John").team("Alpha Team").role("Senior Backend").build();
        when(developerRepository.findByTeam("Alpha Team")).thenReturn(Collections.singletonList(dev1));

        DeveloperMetricsDTO metrics = DeveloperMetricsDTO.builder()
                .developerId(1L)
                .developerName("John")
                .leadTimeDays(2.0)
                .cycleTimeDays(3.0)
                .bugRatePercent(5.0)
                .deploymentFrequencyPerMonth(10.0)
                .prThroughputPerMonth(10.0)
                .healthScore(90.0)
                .completedIssuesCount(10)
                .mergedPRsCount(8)
                .productionBugsCount(1)
                .build();
        when(metricsEngine.calculateMetrics(eq(1L), anyString())).thenReturn(metrics);

        when(deploymentRepository.findByStatus("SUCCESS")).thenReturn(new ArrayList<>());
        
        DeveloperDashboardDTO mockDashboard = DeveloperDashboardDTO.builder()
                .trends(new ArrayList<>())
                .build();
        when(dashboardService.getDashboardData(1L)).thenReturn(mockDashboard);

        when(openRouterClient.getCompletion(anyString(), anyString())).thenReturn("AI team summary text");

        TeamSummaryDTO summary = teamService.getTeamSummary("Alpha Team");

        assertNotNull(summary);
        assertEquals("Alpha Team", summary.getTeamName());
        assertEquals(90.0, summary.getTeamHealthScore());
        assertEquals("AI team summary text", summary.getAiTeamSummary());
        verify(developerRepository, times(1)).findByTeam("Alpha Team");
    }

    @Test
    public void testGetTeamSummary_NoApiKey_LocalSummary() {
        ReflectionTestUtils.setField(teamService, "apiKey", "");

        Developer dev1 = Developer.builder().id(1L).name("John").team("Alpha Team").role("Senior Backend").build();
        when(developerRepository.findByTeam("Alpha Team")).thenReturn(Collections.singletonList(dev1));

        DeveloperMetricsDTO metrics = DeveloperMetricsDTO.builder()
                .developerId(1L)
                .developerName("John")
                .leadTimeDays(2.0)
                .cycleTimeDays(3.0)
                .bugRatePercent(5.0)
                .deploymentFrequencyPerMonth(10.0)
                .prThroughputPerMonth(10.0)
                .healthScore(90.0)
                .completedIssuesCount(10)
                .mergedPRsCount(8)
                .productionBugsCount(1)
                .build();
        when(metricsEngine.calculateMetrics(eq(1L), anyString())).thenReturn(metrics);

        when(deploymentRepository.findByStatus("SUCCESS")).thenReturn(new ArrayList<>());
        
        DeveloperDashboardDTO mockDashboard = DeveloperDashboardDTO.builder()
                .trends(new ArrayList<>())
                .build();
        when(dashboardService.getDashboardData(1L)).thenReturn(mockDashboard);

        TeamSummaryDTO summary = teamService.getTeamSummary("Alpha Team");

        assertNotNull(summary);
        assertFalse(summary.getAiTeamSummary().isEmpty());
        // Verify we never contacted OpenRouter
        verify(openRouterClient, never()).getCompletion(anyString(), anyString());
    }
}
