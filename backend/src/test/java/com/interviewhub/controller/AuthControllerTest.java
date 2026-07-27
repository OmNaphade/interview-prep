package com.interviewhub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewhub.dto.request.LoginRequest;
import com.interviewhub.dto.request.SignupRequest;
import com.interviewhub.dto.response.AuthResponse;
import com.interviewhub.dto.response.UserResponse;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    controllers = AuthController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
@DisplayName("AuthController Tests")
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private AuthService authService;
    @MockBean private PasswordService passwordService;
    @MockBean private CustomUserDetailsService customUserDetailsService;
    @MockBean private JwtProvider jwtProvider;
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

    private AuthResponse mockAuthResponse;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("user-123", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")))
        );

        UserResponse userResponse = new UserResponse();
        userResponse.setId("user-123");
        userResponse.setEmail("test@example.com");
        userResponse.setName("Test User");

        mockAuthResponse = new AuthResponse();
        mockAuthResponse.setToken("mock-jwt-token");
        mockAuthResponse.setRefreshToken("mock-refresh-token");
        mockAuthResponse.setUser(userResponse);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("POST /api/v1/auth/signup - should return 201 with token")
    void signup_Returns201() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setEmail("new@example.com");
        request.setPassword("password123");
        request.setName("New User");

        when(authService.signup(any(SignupRequest.class))).thenReturn(mockAuthResponse);

        mockMvc.perform(post("/api/v1/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("mock-jwt-token"))
                .andExpect(jsonPath("$.user.email").value("test@example.com"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - should return 200 with token")
    void login_Returns200() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");

        when(authService.login(any(LoginRequest.class))).thenReturn(mockAuthResponse);

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-jwt-token"))
                .andExpect(jsonPath("$.user.id").value("user-123"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/change-password - should return 200")
    void changePassword_Returns200() throws Exception {
        mockMvc.perform(post("/api/v1/auth/change-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"oldPass1!\",\"newPassword\":\"newPass1!\"}"))
                .andExpect(status().isOk());
    }
}
