package com.devinsights.controller;

import com.devinsights.entity.Developer;
import com.devinsights.service.DeveloperService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class DeveloperControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DeveloperService developerService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testGetAllDevelopers_Success() throws Exception {
        Developer developer = Developer.builder().id(1L).name("Alice").build();
        when(developerService.getAllDevelopers()).thenReturn(Collections.singletonList(developer));

        mockMvc.perform(get("/api/developers")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alice"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testGetDeveloperById_Success() throws Exception {
        Developer developer = Developer.builder().id(1L).name("Alice").build();
        when(developerService.getDeveloperById(1L)).thenReturn(developer);

        mockMvc.perform(get("/api/developers/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testGetDevelopersByTeam_Success() throws Exception {
        Developer developer = Developer.builder().id(1L).name("Alice").team("Alpha").build();
        when(developerService.getDevelopersByTeam("Alpha")).thenReturn(Collections.singletonList(developer));

        mockMvc.perform(get("/api/developers/team/Alpha")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alice"));
    }
}
