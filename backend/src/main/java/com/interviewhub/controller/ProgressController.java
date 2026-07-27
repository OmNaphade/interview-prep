package com.interviewhub.controller;

import com.interviewhub.entity.TopicProgress;
import com.interviewhub.service.InterviewService;
import com.interviewhub.util.SecurityUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/progress")
public class ProgressController {
    private final InterviewService interviewService;

    public ProgressController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @GetMapping
    public ResponseEntity<List<TopicProgress>> getUserProgress() {
        String userId = SecurityUtil.getCurrentUserId();
        List<TopicProgress> progress = interviewService.getUserProgress(userId);
        return ResponseEntity.ok(progress);
    }

    /**
     * Mark a topic step as done or pending.
     * PUT /api/v1/progress/{topic}/{stepName}
     * Body: { "status": "done" }  or  { "status": "pending" }
     */
    @PutMapping("/{topic}/{stepName}")
    public ResponseEntity<TopicProgress> updateStepProgress(
            @PathVariable String topic,
            @PathVariable String stepName,
            @RequestBody Map<String, String> body) {
        String userId = SecurityUtil.getCurrentUserId();
        String status = body.getOrDefault("status", "done");
        TopicProgress updated = interviewService.updateStepProgress(userId, topic, stepName, status);
        return ResponseEntity.ok(updated);
    }
}
