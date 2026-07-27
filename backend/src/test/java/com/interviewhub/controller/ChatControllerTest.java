package com.interviewhub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.ChatMessage;
import com.interviewhub.entity.ChatSession;
import com.interviewhub.security.JwtProvider;
import com.interviewhub.service.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    controllers = ChatController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
@DisplayName("ChatController Tests")
class ChatControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private ChatService chatService;
    @MockBean private CustomUserDetailsService customUserDetailsService;
    @MockBean private JwtProvider jwtProvider;
    @MockBean private AuthService authService;
    @MockBean private PasswordService passwordService;
    @MockBean private InterviewService interviewService;
    @MockBean private BookmarkService bookmarkService;
    @MockBean private QuestionService questionService;
    @MockBean private AdminService adminService;
    @MockBean private UserService userService;
    @MockBean private DocumentService documentService;
    @MockBean private GroqService groqService;
    @MockBean private OllamaService ollamaService;
    @MockBean private CompositeAiService compositeAiService;
    @MockBean private RagService ragService;
    @MockBean private EmbeddingService embeddingService;
    @MockBean private DocumentParserService documentParserService;

    private ChatSession testSession;
    private ChatMessage testAiMessage;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("user-123", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")))
        );

        testSession = new ChatSession();
        testSession.setId("session-123");
        testSession.setTitle("Test Session");

        testAiMessage = new ChatMessage();
        testAiMessage.setId("msg-456");
        testAiMessage.setSession(testSession);
        testAiMessage.setRole("assistant");
        testAiMessage.setContent("AI response");
        testAiMessage.setModel("groq");
        testAiMessage.setCreatedAt(LocalDateTime.now());
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("POST /api/v1/chat/sessions - should return 201")
    void createSession_Returns201() throws Exception {
        when(chatService.createSession(eq("user-123"), any(), any())).thenReturn(testSession);

        mockMvc.perform(post("/api/v1/chat/sessions")
                .param("title", "Test Session")
                .param("topic", "general"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("session-123"));
    }

    @Test
    @DisplayName("GET /api/v1/chat/sessions - should return sessions page")
    void getSessions_ReturnsSessions() throws Exception {
        PageResponse<ChatSession> response = PageResponse.<ChatSession>builder()
                .content(List.of(testSession))
                .pageNumber(0).pageSize(20).totalElements(1).totalPages(1)
                .first(true).last(true).build();

        when(chatService.getUserSessions(eq("user-123"), any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/chat/sessions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("session-123"));
    }

    @Test
    @DisplayName("POST /api/v1/chat/messages - should call AI and return assistant reply")
    void addMessage_ReturnsAiReply() throws Exception {
        when(chatService.addMessage(eq("session-123"), eq("user-123"), eq("user"), eq("Hello?"), any()))
                .thenReturn(testAiMessage);

        mockMvc.perform(post("/api/v1/chat/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"sessionId\":\"session-123\",\"message\":\"Hello?\",\"model\":\"groq\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("assistant"))
                .andExpect(jsonPath("$.content").value("AI response"));
    }

    @Test
    @DisplayName("DELETE /api/v1/chat/sessions/{id} - should return 200")
    void deleteSession_Returns200() throws Exception {
        doNothing().when(chatService).deleteSession("session-123", "user-123");

        mockMvc.perform(delete("/api/v1/chat/sessions/session-123"))
                .andExpect(status().isOk());

        verify(chatService).deleteSession("session-123", "user-123");
    }
}
