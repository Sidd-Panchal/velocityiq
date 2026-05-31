package com.devinsights.controller;

import com.devinsights.entity.Recommendation;
import com.devinsights.service.RecommendationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class RecommendationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RecommendationService recommendationService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testGetRecommendationsForDeveloper_Success() throws Exception {
        Recommendation rec = Recommendation.builder()
                .id(1L)
                .developerId(1L)
                .description("Improve tests")
                .status("PENDING")
                .build();

        when(recommendationService.getRecommendationsForDeveloper(1L)).thenReturn(Collections.singletonList(rec));

        mockMvc.perform(get("/api/recommendations/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Improve tests"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testUpdateRecommendationStatus_Success() throws Exception {
        Recommendation rec = Recommendation.builder()
                .id(1L)
                .developerId(1L)
                .description("Improve tests")
                .status("IN_PROGRESS")
                .build();

        when(recommendationService.updateRecommendationStatus(1L, "IN_PROGRESS")).thenReturn(rec);

        mockMvc.perform(put("/api/recommendations/1/status")
                .param("status", "IN_PROGRESS")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }
}
