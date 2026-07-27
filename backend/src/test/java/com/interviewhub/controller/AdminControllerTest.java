package com.interviewhub.controller;

import com.interviewhub.dto.response.AdminUserResponse;
import com.interviewhub.dto.response.PageResponse;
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
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    controllers = AdminController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
@DisplayName("AdminController Tests")
class AdminControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private AdminService adminService;
    @MockBean private CustomUserDetailsService customUserDetailsService;
    @MockBean private JwtProvider jwtProvider;
    @MockBean private AuthService authService;
    @MockBean private PasswordService passwordService;
    @MockBean private ChatService chatService;
    @MockBean private InterviewService interviewService;
    @MockBean private BookmarkService bookmarkService;
    @MockBean private QuestionService questionService;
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
            new UsernamePasswordAuthenticationToken("admin-user", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
        );
    }

    @AfterEach
    void tearDown() { SecurityContextHolder.clearContext(); }

    @Test
    @DisplayName("GET /api/v1/admin/users - should return user list")
    void getUsers_ReturnsUsers() throws Exception {
        AdminUserResponse user = new AdminUserResponse();
        user.setId("user-1");
        user.setEmail("user@example.com");
        user.setRole("USER");

        PageResponse<AdminUserResponse> response = PageResponse.<AdminUserResponse>builder()
                .content(List.of(user)).pageNumber(0).pageSize(20)
                .totalElements(1).totalPages(1).first(true).last(true).build();
        when(adminService.getAllUsers(any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("user@example.com"))
                .andExpect(jsonPath("$.content[0].role").value("USER"));
    }

    @Test
    @DisplayName("GET /api/v1/admin/statistics - should return stats map")
    void getStatistics_ReturnsStats() throws Exception {
        when(adminService.getStatistics()).thenReturn(Map.of("totalUsers", 42L));

        mockMvc.perform(get("/api/v1/admin/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").value(42));
    }

    @Test
    @DisplayName("DELETE /api/v1/admin/users/{userId} - should return 200")
    void deleteUser_Returns200() throws Exception {
        doNothing().when(adminService).deleteUser("user-to-delete");

        mockMvc.perform(delete("/api/v1/admin/users/user-to-delete"))
                .andExpect(status().isOk());

        verify(adminService).deleteUser("user-to-delete");
    }
}
