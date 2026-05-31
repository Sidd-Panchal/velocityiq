package com.devinsights.service;

import com.devinsights.entity.Developer;
import com.devinsights.repository.DeveloperRepository;
import com.devinsights.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DeveloperServiceTest {

    @Mock
    private DeveloperRepository developerRepository;

    @InjectMocks
    private DeveloperService developerService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetAllDevelopers() {
        Developer dev1 = Developer.builder().id(1L).name("John").build();
        Developer dev2 = Developer.builder().id(2L).name("Jane").build();
        when(developerRepository.findAll()).thenReturn(Arrays.asList(dev1, dev2));

        List<Developer> list = developerService.getAllDevelopers();
        assertEquals(2, list.size());
        verify(developerRepository, times(1)).findAll();
    }

    @Test
    public void testGetDeveloperById_Success() {
        Developer dev = Developer.builder().id(1L).name("John").build();
        when(developerRepository.findById(1L)).thenReturn(Optional.of(dev));

        Developer found = developerService.getDeveloperById(1L);
        assertNotNull(found);
        assertEquals("John", found.getName());
    }

    @Test
    public void testGetDeveloperById_NotFound() {
        when(developerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            developerService.getDeveloperById(99L);
        });
    }

    @Test
    public void testGetDevelopersByTeam() {
        Developer dev = Developer.builder().id(1L).name("John").team("Alpha").build();
        when(developerRepository.findByTeam("Alpha")).thenReturn(Collections.singletonList(dev));

        List<Developer> list = developerService.getDevelopersByTeam("Alpha");
        assertEquals(1, list.size());
        assertEquals("John", list.get(0).getName());
    }
}
