package com.devinsights.ai;

import com.devinsights.dto.DeveloperMetricsDTO;
import com.devinsights.entity.AIInsight;
import com.devinsights.repository.AIInsightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class AIServiceTest {

    @Mock
    private OpenRouterClient openRouterClient;

    @Mock
    private AIInsightRepository aiInsightRepository;

    @InjectMocks
    private AIService aiService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(aiService, "apiKey", "test-api-key");
    }

    @Test
    public void testGenerateInsight_Success() {
        DeveloperMetricsDTO metrics = DeveloperMetricsDTO.builder()
                .developerId(1L)
                .developerName("Test Developer")
                .leadTimeDays(2.0)
                .cycleTimeDays(3.0)
                .bugRatePercent(5.0)
                .deploymentFrequencyPerMonth(10.0)
                .prThroughputPerMonth(10.0)
                .completedIssuesCount(10)
                .build();

        String rawJson = "```json\n" +
                "{\n" +
                "  \"summary\": \"Excellent work\",\n" +
                "  \"rootCauses\": [\"Good architecture\"],\n" +
                "  \"risks\": [\"None\"],\n" +
                "  \"recommendations\": [\"Keep it up\"],\n" +
                "  \"priority\": \"LOW\"\n" +
                "}\n" +
                "```";

        when(openRouterClient.getCompletion(anyString(), anyString())).thenReturn(rawJson);
        when(aiInsightRepository.save(any(AIInsight.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AIInsight insight = aiService.generateInsight(metrics, "No rules violated");

        assertNotNull(insight);
        assertEquals(1L, insight.getDeveloperId());
        assertEquals("Excellent work", insight.getSummary());
        assertEquals("LOW", insight.getPriority());
        assertEquals(1, insight.getRootCauses().size());
        assertEquals("Good architecture", insight.getRootCauses().get(0));
        verify(openRouterClient, times(1)).getCompletion(anyString(), anyString());
        verify(aiInsightRepository, times(1)).save(any(AIInsight.class));
    }

    @Test
    public void testGenerateInsight_ClientThrowsException_FallbackTriggered() {
        DeveloperMetricsDTO metrics = DeveloperMetricsDTO.builder()
                .developerId(1L)
                .developerName("Test Developer")
                .leadTimeDays(2.0)
                .cycleTimeDays(3.0)
                .bugRatePercent(5.0)
                .deploymentFrequencyPerMonth(10.0)
                .prThroughputPerMonth(10.0)
                .completedIssuesCount(10)
                .build();

        when(openRouterClient.getCompletion(anyString(), anyString())).thenThrow(new RuntimeException("API error"));
        when(aiInsightRepository.save(any(AIInsight.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AIInsight insight = aiService.generateInsight(metrics, "No rules violated");

        assertNotNull(insight);
        assertEquals(1L, insight.getDeveloperId());
        assertFalse(insight.getSummary().isEmpty());
        // Verify it runs the local fallback
        verify(aiInsightRepository, times(1)).save(any(AIInsight.class));
    }

    @Test
    public void testGenerateInsight_NoApiKey_LocalFallbackTriggered() {
        ReflectionTestUtils.setField(aiService, "apiKey", "");

        DeveloperMetricsDTO metrics = DeveloperMetricsDTO.builder()
                .developerId(1L)
                .developerName("Test Developer")
                .leadTimeDays(2.0)
                .cycleTimeDays(3.0)
                .bugRatePercent(5.0)
                .deploymentFrequencyPerMonth(10.0)
                .prThroughputPerMonth(10.0)
                .completedIssuesCount(10)
                .build();

        when(aiInsightRepository.save(any(AIInsight.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AIInsight insight = aiService.generateInsight(metrics, "No rules violated");

        assertNotNull(insight);
        assertEquals(1L, insight.getDeveloperId());
        // Verify local fallback ran directly without calling OpenRouter
        verify(openRouterClient, never()).getCompletion(anyString(), anyString());
        verify(aiInsightRepository, times(1)).save(any(AIInsight.class));
    }
}
