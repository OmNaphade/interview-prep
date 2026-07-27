package com.interviewhub.controller;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.InterviewSession;
import com.interviewhub.service.InterviewService;
import com.interviewhub.util.SecurityUtil;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/interviews")
public class InterviewController {
    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping("/start")
    public ResponseEntity<InterviewSession> startInterview(
            @RequestParam String topic,
            @RequestParam(required = false, defaultValue = "easy") String difficulty) {
        String userId = SecurityUtil.getCurrentUserId();
        InterviewSession session = interviewService.startInterview(userId, topic, difficulty);
        return ResponseEntity.status(HttpStatus.CREATED).body(session);
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<InterviewSession> getSession(@PathVariable String sessionId) {
        String userId = SecurityUtil.getCurrentUserId();
        InterviewSession session = interviewService.getSessionById(sessionId, userId);
        return ResponseEntity.ok(session);
    }

    @PutMapping("/{sessionId}/progress")
    public ResponseEntity<Void> updateProgress(
            @PathVariable String sessionId,
            @RequestParam int questionsAttempted,
            @RequestParam int correctAnswers) {
        String userId = SecurityUtil.getCurrentUserId();
        interviewService.updateSessionProgress(sessionId, userId, questionsAttempted, correctAnswers);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{sessionId}/complete")
    public ResponseEntity<Void> completeInterview(@PathVariable String sessionId) {
        String userId = SecurityUtil.getCurrentUserId();
        interviewService.completeInterview(sessionId, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<PageResponse<InterviewSession>> getSessions(
            @PageableDefault(size = 20, sort = "startedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        String userId = SecurityUtil.getCurrentUserId();
        PageResponse<InterviewSession> response = interviewService.getUserInterviewSessions(userId, pageable);
        return ResponseEntity.ok(response);
    }
}
