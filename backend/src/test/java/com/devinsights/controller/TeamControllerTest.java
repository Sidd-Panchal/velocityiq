package com.devinsights.controller;

import com.devinsights.dto.TeamSummaryDTO;
import com.devinsights.service.TeamService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class TeamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TeamService teamService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testGetTeamSummary_Success() throws Exception {
        TeamSummaryDTO summary = TeamSummaryDTO.builder()
                .teamName("Alpha Team")
                .teamHealthScore(85.0)
                .developers(new ArrayList<>())
                .healthTrends(new ArrayList<>())
                .build();

        when(teamService.getTeamSummary("Alpha Team")).thenReturn(summary);

        mockMvc.perform(get("/api/team/summary")
                .param("teamName", "Alpha Team")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teamName").value("Alpha Team"))
                .andExpect(jsonPath("$.teamHealthScore").value(85.0));
    }
}
