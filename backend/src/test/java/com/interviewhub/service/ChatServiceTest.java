package com.interviewhub.service;

import com.interviewhub.entity.ChatMessage;
import com.interviewhub.entity.ChatSession;
import com.interviewhub.entity.User;
import com.interviewhub.exception.ResourceNotFoundException;
import com.interviewhub.repository.ChatMessageRepository;
import com.interviewhub.repository.ChatSessionRepository;
import com.interviewhub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChatService Tests")
class ChatServiceTest {

    @Mock private ChatSessionRepository chatSessionRepository;
    @Mock private ChatMessageRepository chatMessageRepository;
    @Mock private UserRepository userRepository;
    @Mock private AiService aiService;

    @InjectMocks private ChatService chatService;

    private User testUser;
    private ChatSession testSession;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("user-123");
        testUser.setEmail("test@example.com");

        testSession = new ChatSession();
        testSession.setId("session-123");
        testSession.setUser(testUser);
        testSession.setTitle("Test Session");
    }

    @Test
    @DisplayName("createSession - should create and return session")
    void createSession_Success() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(chatSessionRepository.save(any(ChatSession.class))).thenReturn(testSession);

        ChatSession result = chatService.createSession("user-123", "Test Session", "general");

        assertThat(result.getId()).isEqualTo("session-123");
        assertThat(result.getUser()).isEqualTo(testUser);
        verify(chatSessionRepository).save(any(ChatSession.class));
    }

    @Test
    @DisplayName("createSession - should use default title when title is null")
    void createSession_DefaultTitle() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(chatSessionRepository.save(any(ChatSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ChatSession result = chatService.createSession("user-123", null, null);

        assertThat(result.getTitle()).isEqualTo("New Chat");
    }

    @Test
    @DisplayName("addMessage - should save user message, call AI, and return AI reply")
    void addMessage_CallsAiAndReturnsReply() {
        ChatMessage aiMsg = new ChatMessage();
        aiMsg.setSession(testSession);
        aiMsg.setRole("assistant");
        aiMsg.setContent("AI reply");
        aiMsg.setModel("groq");

        when(chatSessionRepository.findByIdAndUserId("session-123", "user-123"))
                .thenReturn(Optional.of(testSession));
        when(aiService.chat("Hello?")).thenReturn("AI reply");
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(aiMsg);

        ChatMessage result = chatService.addMessage("session-123", "user-123", "user", "Hello?", "groq");

        assertThat(result.getRole()).isEqualTo("assistant");
        assertThat(result.getContent()).isEqualTo("AI reply");
        verify(aiService).chat("Hello?");
        verify(chatMessageRepository, times(2)).save(any(ChatMessage.class));
    }

    @Test
    @DisplayName("addMessage - should return fallback message when AI fails")
    void addMessage_AiFallback() {
        ChatMessage aiMsg = new ChatMessage();
        aiMsg.setRole("assistant");
        aiMsg.setContent("I'm sorry, I'm unable to respond right now. Please try again later.");

        when(chatSessionRepository.findByIdAndUserId("session-123", "user-123"))
                .thenReturn(Optional.of(testSession));
        when(aiService.chat(any())).thenThrow(new RuntimeException("AI unavailable"));
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(aiMsg);

        ChatMessage result = chatService.addMessage("session-123", "user-123", "user", "Hello?", "groq");

        assertThat(result.getContent()).contains("unable to respond");
    }

    @Test
    @DisplayName("deleteSession - should delete session")
    void deleteSession_Success() {
        when(chatSessionRepository.findByIdAndUserId("session-123", "user-123"))
                .thenReturn(Optional.of(testSession));

        chatService.deleteSession("session-123", "user-123");

        verify(chatSessionRepository).delete(testSession);
    }

    @Test
    @DisplayName("getSessionById - should throw when not found")
    void getSessionById_NotFound() {
        when(chatSessionRepository.findByIdAndUserId("missing", "user-123"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.getSessionById("missing", "user-123"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
