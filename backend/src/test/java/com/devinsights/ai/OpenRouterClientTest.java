package com.devinsights.ai;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class OpenRouterClientTest {

    @Mock
    private RestTemplate aiRestTemplate;

    @InjectMocks
    private OpenRouterClient openRouterClient;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(openRouterClient, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(openRouterClient, "apiUrl", "https://openrouter.ai/api/v1");
        ReflectionTestUtils.setField(openRouterClient, "primaryModel", "deepseek/deepseek-r1");
        ReflectionTestUtils.setField(openRouterClient, "fallbackModel1", "qwen/qwen3-32b");
        ReflectionTestUtils.setField(openRouterClient, "fallbackModel2", "google/gemma-3-27b-it");
    }

    @Test
    public void testGetCompletion_PrimarySuccess() {
        String mockResponse = "{\"choices\":[{\"message\":{\"content\":\"Primary response\"}}]}";
        when(aiRestTemplate.postForEntity(anyString(), any(HttpEntity.class), eq(String.class)))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        String result = openRouterClient.getCompletion("System Prompt", "User Prompt");
        assertEquals("Primary response", result);
        verify(aiRestTemplate, times(1)).postForEntity(anyString(), any(HttpEntity.class), eq(String.class));
    }

    @Test
    public void testGetCompletion_PrimaryFail_Fallback1Success() {
        String mockResponseFallback1 = "{\"choices\":[{\"message\":{\"content\":\"Fallback 1 response\"}}]}";
        
        // Mock first call failing, second call succeeding
        when(aiRestTemplate.postForEntity(anyString(), any(HttpEntity.class), eq(String.class)))
                .thenThrow(new RuntimeException("Primary model down"))
                .thenReturn(new ResponseEntity<>(mockResponseFallback1, HttpStatus.OK));

        String result = openRouterClient.getCompletion("System Prompt", "User Prompt");
        assertEquals("Fallback 1 response", result);
        verify(aiRestTemplate, times(2)).postForEntity(anyString(), any(HttpEntity.class), eq(String.class));
    }

    @Test
    public void testGetCompletion_PrimaryAndFallback1Fail_Fallback2Success() {
        String mockResponseFallback2 = "{\"choices\":[{\"message\":{\"content\":\"Fallback 2 response\"}}]}";

        // Mock first and second call failing, third call succeeding
        when(aiRestTemplate.postForEntity(anyString(), any(HttpEntity.class), eq(String.class)))
                .thenThrow(new RuntimeException("Primary model down"))
                .thenThrow(new RuntimeException("Fallback 1 model down"))
                .thenReturn(new ResponseEntity<>(mockResponseFallback2, HttpStatus.OK));

        String result = openRouterClient.getCompletion("System Prompt", "User Prompt");
        assertEquals("Fallback 2 response", result);
        verify(aiRestTemplate, times(3)).postForEntity(anyString(), any(HttpEntity.class), eq(String.class));
    }

    @Test
    public void testGetCompletion_AllFail() {
        when(aiRestTemplate.postForEntity(anyString(), any(HttpEntity.class), eq(String.class)))
                .thenThrow(new RuntimeException("Connection timeout"));

        assertThrows(RuntimeException.class, () -> {
            openRouterClient.getCompletion("System Prompt", "User Prompt");
        });
        verify(aiRestTemplate, times(3)).postForEntity(anyString(), any(HttpEntity.class), eq(String.class));
    }
}
