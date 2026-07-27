package com.interviewhub.controller;

import com.interviewhub.entity.InterviewSession;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    controllers = InterviewController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
@DisplayName("InterviewController Tests")
class InterviewControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private InterviewService interviewService;
    @MockBean private CustomUserDetailsService customUserDetailsService;
    @MockBean private JwtProvider jwtProvider;
    @MockBean private AuthService authService;
    @MockBean private PasswordService passwordService;
    @MockBean private ChatService chatService;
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

    private InterviewSession testSession;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("user-123", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")))
        );

        testSession = new InterviewSession();
        testSession.setId("session-123");
        testSession.setTopic("dsa");
        testSession.setDifficulty("easy");
        testSession.setStatus("active");
        testSession.setTotalQuestions(0);
        testSession.setCorrectAnswers(0);
        testSession.setScore(0.0);
    }

    @AfterEach
    void tearDown() { SecurityContextHolder.clearContext(); }

    @Test
    @DisplayName("POST /api/v1/interviews/start - should return 201")
    void startInterview_Returns201() throws Exception {
        when(interviewService.startInterview("user-123", "dsa", "easy")).thenReturn(testSession);

        mockMvc.perform(post("/api/v1/interviews/start")
                .param("topic", "dsa")
                .param("difficulty", "easy"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("session-123"))
                .andExpect(jsonPath("$.topic").value("dsa"));
    }

    @Test
    @DisplayName("GET /api/v1/interviews/{sessionId} - should return session")
    void getSession_ReturnsSession() throws Exception {
        when(interviewService.getSessionById("session-123", "user-123")).thenReturn(testSession);

        mockMvc.perform(get("/api/v1/interviews/session-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("active"));
    }

    @Test
    @DisplayName("PUT /api/v1/interviews/{sessionId}/progress - should return 200")
    void updateProgress_Returns200() throws Exception {
        doNothing().when(interviewService).updateSessionProgress("session-123", "user-123", 10, 7);

        mockMvc.perform(put("/api/v1/interviews/session-123/progress")
                .param("questionsAttempted", "10")
                .param("correctAnswers", "7"))
                .andExpect(status().isOk());
    }
}
