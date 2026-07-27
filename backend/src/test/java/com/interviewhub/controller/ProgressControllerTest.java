package com.interviewhub.controller;

import com.interviewhub.entity.TopicProgress;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    controllers = ProgressController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
@DisplayName("ProgressController Tests")
class ProgressControllerTest {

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

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("user-123", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")))
        );
    }

    @AfterEach
    void tearDown() { SecurityContextHolder.clearContext(); }

    @Test
    @DisplayName("GET /api/v1/progress - should return list of progress")
    void getUserProgress_ReturnsList() throws Exception {
        TopicProgress progress = new TopicProgress();
        progress.setTopic("dsa");
        progress.setCompletedSteps("theory");

        when(interviewService.getUserProgress("user-123")).thenReturn(List.of(progress));

        mockMvc.perform(get("/api/v1/progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].topic").value("dsa"));
    }

    @Test
    @DisplayName("PUT /api/v1/progress/{topic}/{stepName} - should return updated progress")
    void updateStepProgress_ReturnsUpdated() throws Exception {
        TopicProgress progress = new TopicProgress();
        progress.setTopic("dsa");
        progress.setCompletedSteps("theory");

        when(interviewService.updateStepProgress("user-123", "dsa", "theory", "done"))
                .thenReturn(progress);

        mockMvc.perform(put("/api/v1/progress/dsa/theory")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"done\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topic").value("dsa"))
                .andExpect(jsonPath("$.completedSteps").value("theory"));
    }
}
