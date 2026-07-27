package com.interviewhub.service;

import com.interviewhub.entity.Bookmark;
import com.interviewhub.entity.User;
import com.interviewhub.exception.BadRequestException;
import com.interviewhub.exception.ResourceNotFoundException;
import com.interviewhub.repository.BookmarkRepository;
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
@DisplayName("BookmarkService Tests")
class BookmarkServiceTest {

    @Mock private BookmarkRepository bookmarkRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private BookmarkService bookmarkService;

    private User testUser;
    private Bookmark testBookmark;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("user-123");

        testBookmark = new Bookmark();
        testBookmark.setId("bookmark-123");
        testBookmark.setUser(testUser);
        testBookmark.setQuestionId("q-456");
    }

    @Test
    @DisplayName("addBookmark - should add bookmark successfully")
    void addBookmark_Success() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(bookmarkRepository.existsByUserIdAndQuestionId("user-123", "q-456")).thenReturn(false);
        when(bookmarkRepository.save(any(Bookmark.class))).thenReturn(testBookmark);

        Bookmark result = bookmarkService.addBookmark("user-123", "q-456");

        assertThat(result.getId()).isEqualTo("bookmark-123");
        verify(bookmarkRepository).save(any(Bookmark.class));
    }

    @Test
    @DisplayName("addBookmark - should throw BadRequestException when already bookmarked")
    void addBookmark_AlreadyBookmarked() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(bookmarkRepository.existsByUserIdAndQuestionId("user-123", "q-456")).thenReturn(true);

        assertThatThrownBy(() -> bookmarkService.addBookmark("user-123", "q-456"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already bookmarked");
    }

    @Test
    @DisplayName("removeBookmark - should delete bookmark")
    void removeBookmark_Success() {
        when(bookmarkRepository.findByUserIdAndQuestionId("user-123", "q-456"))
                .thenReturn(Optional.of(testBookmark));

        bookmarkService.removeBookmark("user-123", "q-456");

        verify(bookmarkRepository).delete(testBookmark);
    }

    @Test
    @DisplayName("removeBookmark - should throw when not found")
    void removeBookmark_NotFound() {
        when(bookmarkRepository.findByUserIdAndQuestionId("user-123", "q-999"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookmarkService.removeBookmark("user-123", "q-999"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("isBookmarked - should return true when bookmarked")
    void isBookmarked_True() {
        when(bookmarkRepository.existsByUserIdAndQuestionId("user-123", "q-456")).thenReturn(true);
        assertThat(bookmarkService.isBookmarked("user-123", "q-456")).isTrue();
    }

    @Test
    @DisplayName("isBookmarked - should return false when not bookmarked")
    void isBookmarked_False() {
        when(bookmarkRepository.existsByUserIdAndQuestionId("user-123", "q-999")).thenReturn(false);
        assertThat(bookmarkService.isBookmarked("user-123", "q-999")).isFalse();
    }
}
