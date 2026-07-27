package com.interviewhub.controller;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.Bookmark;
import com.interviewhub.service.BookmarkService;
import com.interviewhub.util.SecurityUtil;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookmarks")
public class BookmarkController {
    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @PostMapping
    public ResponseEntity<Bookmark> addBookmark(@RequestParam String questionId) {
        String userId = SecurityUtil.getCurrentUserId();
        Bookmark bookmark = bookmarkService.addBookmark(userId, questionId);
        return ResponseEntity.status(HttpStatus.CREATED).body(bookmark);
    }

    @DeleteMapping
    public ResponseEntity<Void> removeBookmark(@RequestParam String questionId) {
        String userId = SecurityUtil.getCurrentUserId();
        bookmarkService.removeBookmark(userId, questionId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> isBookmarked(@RequestParam String questionId) {
        String userId = SecurityUtil.getCurrentUserId();
        boolean isBookmarked = bookmarkService.isBookmarked(userId, questionId);
        return ResponseEntity.ok(isBookmarked);
    }

    @GetMapping
    public ResponseEntity<PageResponse<Bookmark>> getBookmarks(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        String userId = SecurityUtil.getCurrentUserId();
        PageResponse<Bookmark> response = bookmarkService.getUserBookmarks(userId, pageable);
        return ResponseEntity.ok(response);
    }
}
