package com.devinsights.controller;

import com.devinsights.ai.AIService;
import com.devinsights.dto.DeveloperMetricsDTO;
import com.devinsights.entity.AIInsight;
import com.devinsights.entity.Developer;
import com.devinsights.metrics.MetricsEngine;
import com.devinsights.service.DeveloperService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AIControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AIService aiService;

    @MockBean
    private DeveloperService developerService;

    @MockBean
    private MetricsEngine metricsEngine;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testAnalyzeDeveloper_Success() throws Exception {
        Developer developer = Developer.builder().id(1L).name("Alice").build();
        DeveloperMetricsDTO metrics = DeveloperMetricsDTO.builder().developerId(1L).developerName("Alice").build();
        AIInsight insight = AIInsight.builder().developerId(1L).summary("Looks good").priority("LOW").build();

        when(developerService.getDeveloperById(1L)).thenReturn(developer);
        when(metricsEngine.calculateMetrics(eq(1L), anyString())).thenReturn(metrics);
        when(aiService.generateInsight(any(DeveloperMetricsDTO.class), anyString())).thenReturn(insight);

        Map<String, Long> payload = new HashMap<>();
        payload.put("developerId", 1L);

        mockMvc.perform(post("/api/ai/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").value("Looks good"))
                .andExpect(jsonPath("$.priority").value("LOW"));
    }
}
