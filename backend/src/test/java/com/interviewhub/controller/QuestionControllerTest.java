package com.interviewhub.controller;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.Question;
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
    controllers = QuestionController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
@DisplayName("QuestionController Tests")
class QuestionControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private QuestionService questionService;
    @MockBean private CustomUserDetailsService customUserDetailsService;
    @MockBean private JwtProvider jwtProvider;
    @MockBean private AuthService authService;
    @MockBean private PasswordService passwordService;
    @MockBean private ChatService chatService;
    @MockBean private InterviewService interviewService;
    @MockBean private BookmarkService bookmarkService;
    @MockBean private AdminService adminService;
    @MockBean private UserService userService;
    @MockBean private DocumentService documentService;
    @MockBean private GroqService groqService;
    @MockBean private OllamaService ollamaService;
    @MockBean private CompositeAiService compositeAiService;
    @MockBean private RagService ragService;
    @MockBean private EmbeddingService embeddingService;
    @MockBean private DocumentParserService documentParserService;

    private Question testQuestion;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("user-123", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")))
        );

        testQuestion = new Question();
        testQuestion.setId("q-123");
        testQuestion.setQuestionText("What is a binary tree?");
        testQuestion.setCategory("dsa");
        testQuestion.setDifficulty("medium");
    }

    @AfterEach
    void tearDown() { SecurityContextHolder.clearContext(); }

    @Test
    @DisplayName("GET /api/v1/questions/category/{category} - should return paginated questions")
    void getByCategory_ReturnsPaginated() throws Exception {
        PageResponse<Question> response = PageResponse.<Question>builder()
                .content(List.of(testQuestion)).pageNumber(0).pageSize(20)
                .totalElements(1).totalPages(1).first(true).last(true).build();

        when(questionService.getQuestionsByCategory(eq("dsa"), any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/questions/category/dsa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("q-123"))
                .andExpect(jsonPath("$.content[0].category").value("dsa"));
    }

    @Test
    @DisplayName("GET /api/v1/questions/{questionId} - should return question")
    void getQuestion_ReturnsQuestion() throws Exception {
        when(questionService.getQuestionById("q-123")).thenReturn(testQuestion);

        mockMvc.perform(get("/api/v1/questions/q-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("q-123"))
                .andExpect(jsonPath("$.questionText").value("What is a binary tree?"));
    }

    @Test
    @DisplayName("DELETE /api/v1/questions/{id} - should return 200")
    void deleteQuestion_Returns200() throws Exception {
        doNothing().when(questionService).deleteQuestion("q-123", "user-123");

        mockMvc.perform(delete("/api/v1/questions/q-123"))
                .andExpect(status().isOk());
    }
}
