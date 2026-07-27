package com.interviewhub.controller;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.Bookmark;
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
    controllers = BookmarkController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
@DisplayName("BookmarkController Tests")
class BookmarkControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private BookmarkService bookmarkService;
    @MockBean private CustomUserDetailsService customUserDetailsService;
    @MockBean private JwtProvider jwtProvider;
    @MockBean private AuthService authService;
    @MockBean private PasswordService passwordService;
    @MockBean private ChatService chatService;
    @MockBean private InterviewService interviewService;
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
    @DisplayName("POST /api/v1/bookmarks - should return 201")
    void addBookmark_Returns201() throws Exception {
        Bookmark bookmark = new Bookmark();
        bookmark.setId("bm-1");
        bookmark.setQuestionId("q-456");
        when(bookmarkService.addBookmark("user-123", "q-456")).thenReturn(bookmark);

        mockMvc.perform(post("/api/v1/bookmarks").param("questionId", "q-456"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("bm-1"));
    }

    @Test
    @DisplayName("DELETE /api/v1/bookmarks - should return 200")
    void removeBookmark_Returns200() throws Exception {
        doNothing().when(bookmarkService).removeBookmark("user-123", "q-456");

        mockMvc.perform(delete("/api/v1/bookmarks").param("questionId", "q-456"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/bookmarks/check - should return true when bookmarked")
    void isBookmarked_ReturnsTrue() throws Exception {
        when(bookmarkService.isBookmarked("user-123", "q-456")).thenReturn(true);

        mockMvc.perform(get("/api/v1/bookmarks/check").param("questionId", "q-456"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @DisplayName("GET /api/v1/bookmarks - should return bookmarks page")
    void getBookmarks_ReturnsPage() throws Exception {
        PageResponse<Bookmark> response = PageResponse.<Bookmark>builder()
                .content(List.of()).pageNumber(0).pageSize(20)
                .totalElements(0).totalPages(0).first(true).last(true).build();
        when(bookmarkService.getUserBookmarks(eq("user-123"), any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/bookmarks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }
}
