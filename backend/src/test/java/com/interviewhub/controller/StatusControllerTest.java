package com.interviewhub.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.interviewhub.security.JwtProvider;
import com.interviewhub.service.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    controllers = StatusController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
@DisplayName("StatusController Tests")
class StatusControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private CustomUserDetailsService customUserDetailsService;
    @MockBean private JwtProvider jwtProvider;
    @MockBean private AuthService authService;
    @MockBean private PasswordService passwordService;
    @MockBean private ChatService chatService;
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

    @Test
    @DisplayName("GET /api/v1/status/health - should return 200 with message")
    void health_Returns200() throws Exception {
        mockMvc.perform(get("/api/v1/status/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Application is running"));
    }

    @Test
    @DisplayName("GET /api/v1/status/ready - should return 200 with message")
    void ready_Returns200() throws Exception {
        mockMvc.perform(get("/api/v1/status/ready"))
                .andExpect(status().isOk())
                .andExpect(content().string("Application is ready"));
    }
}
