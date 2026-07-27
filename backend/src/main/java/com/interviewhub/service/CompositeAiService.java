package com.interviewhub.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class CompositeAiService implements AiService {
    private static final Logger log = LoggerFactory.getLogger(CompositeAiService.class);
    private final AiService groqService;
    private final AiService ollamaService;

    public CompositeAiService(@Qualifier("groqService") AiService groqService,
                              @Qualifier("ollamaService") AiService ollamaService) {
        this.groqService = groqService;
        this.ollamaService = ollamaService;
    }

    @Override
    public String chat(String message) {
        try {
            return groqService.chat(message);
        } catch (Exception e) {
            log.warn("Groq unavailable, falling back to Ollama: {}", e.getMessage());
            if (ollamaService.isAvailable()) {
                return ollamaService.chat(message);
            }
            throw e;
        }
    }

    @Override
    public String reviewCode(String code, String language) {
        try {
            return groqService.reviewCode(code, language);
        } catch (Exception e) {
            log.warn("Groq unavailable for code review, falling back to Ollama");
            if (ollamaService.isAvailable()) {
                return ollamaService.reviewCode(code, language);
            }
            throw e;
        }
    }

    @Override
    public String getHint(String topic, String question) {
        try {
            return groqService.getHint(topic, question);
        } catch (Exception e) {
            log.warn("Groq unavailable for hint, falling back to Ollama");
            if (ollamaService.isAvailable()) {
                return ollamaService.getHint(topic, question);
            }
            throw e;
        }
    }

    @Override
    public boolean isAvailable() {
        return groqService.isAvailable() || ollamaService.isAvailable();
    }
}
