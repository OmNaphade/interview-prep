package com.interviewhub.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewhub.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class EmbeddingService {
    private final RestTemplate restTemplate;
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    @Autowired
    public EmbeddingService(RestTemplate restTemplate, AppProperties appProperties, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.appProperties = appProperties;
        this.objectMapper = objectMapper;
    }

    public byte[] generateEmbedding(String text) {
        try {
            String ollamaUrl = appProperties.getExternal().getOllamaUrl();
            String embedModel = "nomic-embed-text";

            Map<String, Object> request = new HashMap<>();
            request.put("model", embedModel);
            request.put("prompt", text);

            String response = restTemplate.postForObject(
                    ollamaUrl + "/api/embeddings",
                    request,
                    String.class
            );

            if (response != null) {
                JsonNode root = objectMapper.readTree(response);
                JsonNode embeddingArray = root.get("embedding");
                if (embeddingArray != null && embeddingArray.isArray()) {
                    double[] embedding = objectMapper.convertValue(embeddingArray, double[].class);
                    return serializeEmbedding(embedding);
                }
            }

            log.warn("Failed to generate embedding from Ollama");
            return new byte[0];
        } catch (Exception e) {
            log.error("Error generating embedding: {}", e.getMessage());
            return new byte[0];
        }
    }

    private byte[] serializeEmbedding(double[] embedding) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(embedding[i]);
        }
        return Base64.getEncoder().encode(sb.toString().getBytes());
    }
}
