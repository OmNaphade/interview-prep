package com.interviewhub.controller;

import com.interviewhub.dto.request.ChatRequest;
import com.interviewhub.dto.response.ChatResponse;
import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.ChatMessage;
import com.interviewhub.entity.ChatSession;
import com.interviewhub.service.ChatService;
import com.interviewhub.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/sessions")
    public ResponseEntity<ChatSession> createSession(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String topic) {
        String userId = SecurityUtil.getCurrentUserId();
        ChatSession session = chatService.createSession(userId, title, topic);
        return ResponseEntity.status(HttpStatus.CREATED).body(session);
    }

    @GetMapping("/sessions")
    public ResponseEntity<PageResponse<ChatSession>> getSessions(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        String userId = SecurityUtil.getCurrentUserId();
        PageResponse<ChatSession> response = chatService.getUserSessions(userId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ChatSession> getSession(@PathVariable String sessionId) {
        String userId = SecurityUtil.getCurrentUserId();
        ChatSession session = chatService.getSessionById(sessionId, userId);
        return ResponseEntity.ok(session);
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<Void> deleteSession(@PathVariable String sessionId) {
        String userId = SecurityUtil.getCurrentUserId();
        chatService.deleteSession(sessionId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/messages")
    public ResponseEntity<ChatResponse> addMessage(@Valid @RequestBody ChatRequest request) {
        String userId = SecurityUtil.getCurrentUserId();
        ChatMessage message = chatService.addMessage(
                request.getSessionId(),
                userId,
                "user",
                request.getMessage(),
                request.getModel() != null ? request.getModel() : "ollama"
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(message));
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public ResponseEntity<List<ChatResponse>> getMessages(@PathVariable String sessionId) {
        String userId = SecurityUtil.getCurrentUserId();
        List<ChatMessage> messages = chatService.getSessionMessages(sessionId, userId);
        List<ChatResponse> responses = messages.stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/sessions/{sessionId}/messages/paginated")
    public ResponseEntity<PageResponse<ChatResponse>> getMessagesPaginated(
            @PathVariable String sessionId,
            @PageableDefault(size = 50, sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable) {
        String userId = SecurityUtil.getCurrentUserId();
        PageResponse<ChatMessage> response = chatService.getSessionMessagesPaginated(sessionId, userId, pageable);

        PageResponse<ChatResponse> chatResponses = PageResponse.<ChatResponse>builder()
                .content(response.getContent().stream()
                        .map(this::mapToResponse)
                        .toList())
                .pageNumber(response.getPageNumber())
                .pageSize(response.getPageSize())
                .totalElements(response.getTotalElements())
                .totalPages(response.getTotalPages())
                .first(response.isFirst())
                .last(response.isLast())
                .build();

        return ResponseEntity.ok(chatResponses);
    }

    private ChatResponse mapToResponse(ChatMessage message) {
        ChatResponse response = new ChatResponse();
        response.setId(message.getId());
        response.setSessionId(message.getSession().getId());
        response.setRole(message.getRole());
        response.setContent(message.getContent());
        response.setModel(message.getModel());
        response.setCreatedAt(message.getCreatedAt());
        return response;
    }
}
