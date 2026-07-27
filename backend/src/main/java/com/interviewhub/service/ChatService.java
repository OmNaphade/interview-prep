package com.interviewhub.service;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.ChatMessage;
import com.interviewhub.entity.ChatSession;
import com.interviewhub.entity.User;
import com.interviewhub.exception.ResourceNotFoundException;
import com.interviewhub.repository.ChatMessageRepository;
import com.interviewhub.repository.ChatSessionRepository;
import com.interviewhub.repository.UserRepository;
import com.interviewhub.util.PageResponseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ChatService {
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final AiService aiService;

    @Autowired
    public ChatService(ChatSessionRepository chatSessionRepository,
                       ChatMessageRepository chatMessageRepository,
                       UserRepository userRepository,
                       AiService aiService) {
        this.chatSessionRepository = chatSessionRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
        this.aiService = aiService;
    }

    public ChatSession createSession(String userId, String title, String topic) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ChatSession session = new ChatSession();
        session.setUser(user);
        session.setTitle(title != null ? title : "New Chat");
        session.setTopic(topic);

        ChatSession savedSession = chatSessionRepository.save(session);
        log.info("Chat session created for user: {}", userId);
        return savedSession;
    }

    public PageResponse<ChatSession> getUserSessions(String userId, Pageable pageable) {
        Page<ChatSession> sessions = chatSessionRepository.findByUserId(userId, pageable);
        return PageResponseMapper.toPageResponse(sessions);
    }

    public ChatSession getSessionById(String sessionId, String userId) {
        return chatSessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
    }

    public void deleteSession(String sessionId, String userId) {
        ChatSession session = getSessionById(sessionId, userId);
        chatSessionRepository.delete(session);
        log.info("Chat session deleted: {}", sessionId);
    }

    public ChatMessage addMessage(String sessionId, String userId, String role, String content, String model) {
        ChatSession session = getSessionById(sessionId, userId);

        // Save the user message
        ChatMessage userMessage = new ChatMessage();
        userMessage.setSession(session);
        userMessage.setRole(role);
        userMessage.setContent(content);
        userMessage.setModel(model);
        chatMessageRepository.save(userMessage);
        log.debug("User message saved to session: {}", sessionId);

        // Generate and save AI reply
        String aiReply;
        try {
            aiReply = aiService.chat(content);
        } catch (Exception e) {
            log.error("AI service failed for session {}: {}", sessionId, e.getMessage());
            aiReply = "I'm sorry, I'm unable to respond right now. Please try again later.";
        }

        ChatMessage aiMessage = new ChatMessage();
        aiMessage.setSession(session);
        aiMessage.setRole("assistant");
        aiMessage.setContent(aiReply);
        aiMessage.setModel(model);

        ChatMessage saved = chatMessageRepository.save(aiMessage);
        log.debug("AI reply saved to session: {}", sessionId);
        return saved;
    }

    public List<ChatMessage> getSessionMessages(String sessionId, String userId) {
        getSessionById(sessionId, userId);
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    public PageResponse<ChatMessage> getSessionMessagesPaginated(String sessionId, String userId, Pageable pageable) {
        getSessionById(sessionId, userId);
        Page<ChatMessage> messages = chatMessageRepository.findBySessionId(sessionId, pageable);
        return PageResponseMapper.toPageResponse(messages);
    }
}
