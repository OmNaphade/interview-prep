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

import java.util.HashMap;
import java.util.Map;

@Service
public class OllamaService implements AiService {
    private final RestTemplate restTemplate;
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;

    private static final Logger log = LoggerFactory.getLogger(OllamaService.class);

    @Autowired
    public OllamaService(RestTemplate restTemplate, AppProperties appProperties, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.appProperties = appProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    public String chat(String message) {
        try {
            String baseUrl = appProperties.getExternal().getOllamaUrl();

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", appProperties.getExternal().getOllamaModel());
            requestBody.put("prompt", message);
            requestBody.put("temperature", 0.7);
            requestBody.put("top_p", 0.9);
            requestBody.put("top_k", 40);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    baseUrl + "/api/generate",
                    HttpMethod.POST,
                    request,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String[] lines = response.getBody().split("\n");
                StringBuilder result = new StringBuilder();
                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        try {
                            JsonNode node = objectMapper.readTree(line);
                            String text = node.path("response").asText();
                            result.append(text);
                        } catch (Exception e) {
                            log.debug("Failed to parse line: {}", line);
                        }
                    }
                }
                return result.toString().trim();
            }

            log.warn("Ollama returned status: {}", response.getStatusCode());
            return "Unable to process request";

        } catch (Exception e) {
            log.error("Error calling Ollama: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get response from local AI");
        }
    }

    @Override
    public String reviewCode(String code, String language) {
        String prompt = String.format(
                "Review this %s code:\n```\n%s\n```\nProvide suggestions for improvement.",
                language, code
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

    public String getExplanation(String topic, String concept) {
        String prompt = String.format(
                "Explain %s in the context of %s in a simple, easy-to-understand way.",
                concept, topic
        );
        return chat(prompt);
    }

    @Override
    public boolean isAvailable() {
        try {
            String baseUrl = appProperties.getExternal().getOllamaUrl();
            ResponseEntity<String> response = restTemplate.getForEntity(
                    baseUrl + "/api/tags",
                    String.class
            );

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.debug("Ollama not available: {}", e.getMessage());
            return false;
        }
    }
}
