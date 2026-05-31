package com.devinsights.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class OpenRouterClient {

    private static final Logger log = LoggerFactory.getLogger(OpenRouterClient.class);

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.url}")
    private String apiUrl;

    @Value("${openrouter.model.primary}")
    private String primaryModel;

    @Value("${openrouter.model.fallback1}")
    private String fallbackModel1;

    @Value("${openrouter.model.fallback2}")
    private String fallbackModel2;

    @Autowired
    private RestTemplate aiRestTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String getCompletion(String systemPrompt, String userPrompt) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("OpenRouter API key is not configured");
        }

        // Try primary model first
        try {
            return callModel(primaryModel, systemPrompt, userPrompt);
        } catch (Exception e) {
            log.warn("Failed to call primary model [{}], trying fallback 1 [{}]. Error: {}", 
                    primaryModel, fallbackModel1, e.getMessage());
            try {
                return callModel(fallbackModel1, systemPrompt, userPrompt);
            } catch (Exception ex) {
                log.warn("Failed to call fallback 1 [{}], trying fallback 2 [{}]. Error: {}", 
                        fallbackModel1, fallbackModel2, ex.getMessage());
                try {
                    return callModel(fallbackModel2, systemPrompt, userPrompt);
                } catch (Exception ex2) {
                    log.error("Failed to call fallback 2 [{}]. Error: {}", fallbackModel2, ex2.getMessage());
                    throw new RuntimeException("All OpenRouter AI models failed: " + ex2.getMessage(), ex2);
                }
            }
        }
    }

    private String callModel(String model, String systemPrompt, String userPrompt) throws Exception {
        String endpoint = apiUrl + "/chat/completions";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);
        headers.set("HTTP-Referer", "http://localhost:8080");
        headers.set("X-Title", "DevInsights Productivity Platform");

        // Prepare request body
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));
        requestBody.put("messages", messages);

        // OpenRouter free models do not support json_object in response_format consistently,
        // so we prompt for JSON in the text and parse it.

        String jsonBody = objectMapper.writeValueAsString(requestBody);
        HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

        log.debug("Calling OpenRouter Model: {} at endpoint: {}", model, endpoint);
        ResponseEntity<String> response = aiRestTemplate.postForEntity(endpoint, entity, String.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            if (!contentNode.isMissingNode()) {
                return contentNode.asText();
            }
            throw new RuntimeException("Unexpected response structure from OpenRouter");
        } else {
            throw new RuntimeException("Received HTTP status " + response.getStatusCode() + " from OpenRouter");
        }
    }
}
