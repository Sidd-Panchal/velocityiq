package com.devinsights.service;

import com.devinsights.entity.Recommendation;
import com.devinsights.repository.RecommendationRepository;
import com.devinsights.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RecommendationServiceTest {

    @Mock
    private RecommendationRepository recommendationRepository;

    @InjectMocks
    private RecommendationService recommendationService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetRecommendationsForDeveloper() {
        Recommendation rec = Recommendation.builder().id(1L).developerId(1L).description("Fix bug").status("PENDING").build();
        when(recommendationRepository.findByDeveloperId(1L)).thenReturn(Collections.singletonList(rec));

        List<Recommendation> list = recommendationService.getRecommendationsForDeveloper(1L);
        assertEquals(1, list.size());
        assertEquals("Fix bug", list.get(0).getDescription());
    }

    @Test
    public void testGetPendingRecommendationsForDeveloper() {
        Recommendation rec = Recommendation.builder().id(1L).developerId(1L).description("Fix bug").status("PENDING").build();
        when(recommendationRepository.findByDeveloperIdAndStatus(1L, "PENDING")).thenReturn(Collections.singletonList(rec));

        List<Recommendation> list = recommendationService.getPendingRecommendationsForDeveloper(1L);
        assertEquals(1, list.size());
        assertEquals("PENDING", list.get(0).getStatus());
    }

    @Test
    public void testUpdateRecommendationStatus_Success() {
        Recommendation rec = Recommendation.builder().id(1L).developerId(1L).description("Fix bug").status("PENDING").build();
        when(recommendationRepository.findById(1L)).thenReturn(Optional.of(rec));
        when(recommendationRepository.save(any(Recommendation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Recommendation updated = recommendationService.updateRecommendationStatus(1L, "IN_PROGRESS");
        assertEquals("IN_PROGRESS", updated.getStatus());
        verify(recommendationRepository, times(1)).save(rec);
    }

    @Test
    public void testUpdateRecommendationStatus_InvalidStatus() {
        Recommendation rec = Recommendation.builder().id(1L).developerId(1L).description("Fix bug").status("PENDING").build();
        when(recommendationRepository.findById(1L)).thenReturn(Optional.of(rec));

        assertThrows(IllegalArgumentException.class, () -> {
            recommendationService.updateRecommendationStatus(1L, "COMPLETED"); // Valid are PENDING, IN_PROGRESS, RESOLVED
        });
    }

    @Test
    public void testUpdateRecommendationStatus_NotFound() {
        when(recommendationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            recommendationService.updateRecommendationStatus(99L, "RESOLVED");
        });
    }
}
