package com.devinsights.controller;

import com.devinsights.dto.*;
import com.devinsights.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DashboardService dashboardService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testGetDashboardData_Success() throws Exception {
        DeveloperDashboardDTO response = DeveloperDashboardDTO.builder()
                .developerId(1L)
                .developerName("Alice")
                .developerTeam("Alpha Team")
                .developerRole("Developer")
                .build();

        when(dashboardService.getDashboardData(1L)).thenReturn(response);

        mockMvc.perform(get("/api/dashboard/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerName").value("Alice"))
                .andExpect(jsonPath("$.developerTeam").value("Alpha Team"))
                .andExpect(jsonPath("$.developerRole").value("Developer"));
    }

    @Test
    public void testGetDashboardData_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/dashboard/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }
}
