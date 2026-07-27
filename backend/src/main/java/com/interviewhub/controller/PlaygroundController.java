package com.interviewhub.controller;

import com.interviewhub.service.AiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/playground")
public class PlaygroundController {
    private final AiService aiService;

    public PlaygroundController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/hint")
    public ResponseEntity<Map<String, String>> getHint(
            @RequestParam String topic,
            @RequestParam String question) {
        String hint = aiService.getHint(topic, question);
        return ResponseEntity.ok(Map.of("hint", hint));
    }

    @PostMapping("/review")
    public ResponseEntity<Map<String, String>> reviewCode(
            @RequestParam String code,
            @RequestParam(defaultValue = "javascript") String language) {
        String review = aiService.reviewCode(code, language);
        return ResponseEntity.ok(Map.of("review", review));
    }

    @PostMapping("/explain")
    public ResponseEntity<Map<String, String>> explainConcept(
            @RequestParam String topic,
            @RequestParam String concept) {
        String explanation = aiService.getHint(topic, concept);
        return ResponseEntity.ok(Map.of("explanation", explanation));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getPlaygroundStatus() {
        return ResponseEntity.ok(Map.of("ai_available", aiService.isAvailable()));
    }
}
