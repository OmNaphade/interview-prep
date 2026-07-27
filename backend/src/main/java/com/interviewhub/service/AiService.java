package com.interviewhub.service;

public interface AiService {
    String chat(String message);
    String reviewCode(String code, String language);
    String getHint(String topic, String question);
    boolean isAvailable();
}
