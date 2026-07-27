package com.interviewhub.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewhub.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GroqService implements AiService {
    private final RestTemplate restTemplate;
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;

    private static final Logger log = LoggerFactory.getLogger(GroqService.class);

    @Autowired
    public GroqService(RestTemplate restTemplate, AppProperties appProperties, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.appProperties = appProperties;
        this.objectMapper = objectMapper;
    }

    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    @Override
    public String chat(String message) {
        try {
            String apiKey = appProperties.getExternal().getGroqApiKey();
            if (apiKey == null || apiKey.isEmpty()) {
                log.warn("Groq API key not configured");
                return "AI service not available";
            }

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", appProperties.getExternal().getGroqModel());
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 1024);

            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", message);
            messages.add(userMessage);

            requestBody.put("messages", messages);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Content-Type", "application/json");

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    GROQ_API_URL,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                return root.path("choices")
                        .get(0)
                        .path("message")
                        .path("content")
                        .asText();
            }

            log.warn("Groq API returned status: {}", response.getStatusCode());
            return "Unable to process request";

        } catch (Exception e) {
            log.error("Error calling Groq API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get response from AI");
        }
    }

    @Override
    public String reviewCode(String code, String language) {
        String prompt = String.format(
                "Please review the following %s code and provide suggestions for improvement:\n\n```%s\n%s\n```",
                language, language, code
        );
        return chat(prompt);
    }

    @Override
    public String getHint(String topic, String question) {
        String prompt = String.format(
                "User is learning about %s. They asked: '%s'. Provide a helpful hint without giving away the answer.",
                topic, question
        );
        return chat(prompt);
    }

    @Override
    public boolean isAvailable() { return true; }
}
