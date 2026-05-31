package com.devinsights.controller;

import com.devinsights.dto.DeveloperMetricsDTO;
import com.devinsights.entity.Developer;
import com.devinsights.metrics.MetricsEngine;
import com.devinsights.service.DeveloperService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class MetricsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MetricsEngine metricsEngine;

    @MockBean
    private DeveloperService developerService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testGetDeveloperMetrics_Success() throws Exception {
        Developer developer = Developer.builder()
                .id(1L)
                .name("Alice")
                .build();

        DeveloperMetricsDTO metrics = DeveloperMetricsDTO.builder()
                .developerId(1L)
                .developerName("Alice")
                .healthScore(85.0)
                .build();

        when(developerService.getDeveloperById(1L)).thenReturn(developer);
        when(metricsEngine.calculateMetrics(eq(1L), anyString())).thenReturn(metrics);

        mockMvc.perform(get("/api/metrics/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerName").value("Alice"))
                .andExpect(jsonPath("$.healthScore").value(85.0));
    }
}
