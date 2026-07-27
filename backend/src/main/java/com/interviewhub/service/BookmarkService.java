package com.interviewhub.service;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.Bookmark;
import com.interviewhub.entity.User;
import com.interviewhub.exception.BadRequestException;
import com.interviewhub.exception.ResourceNotFoundException;
import com.interviewhub.repository.BookmarkRepository;
import com.interviewhub.repository.UserRepository;
import com.interviewhub.util.PageResponseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookmarkService {
    private static final Logger log = LoggerFactory.getLogger(BookmarkService.class);
    private final BookmarkRepository bookmarkRepository;
    private final UserRepository userRepository;

    @Autowired
    public BookmarkService(BookmarkRepository bookmarkRepository, UserRepository userRepository) {
        this.bookmarkRepository = bookmarkRepository;
        this.userRepository = userRepository;
    }

    public Bookmark addBookmark(String userId, String questionId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (bookmarkRepository.existsByUserIdAndQuestionId(userId, questionId)) {
            throw new BadRequestException("Question is already bookmarked");
        }

        Bookmark bookmark = new Bookmark();
        bookmark.setUser(user);
        bookmark.setQuestionId(questionId);
        bookmark.setResourceType("question");

        Bookmark savedBookmark = bookmarkRepository.save(bookmark);
        log.info("Bookmark added for user: {}, question: {}", userId, questionId);
        return savedBookmark;
    }

    public void removeBookmark(String userId, String questionId) {
        Bookmark bookmark = bookmarkRepository.findByUserIdAndQuestionId(userId, questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Bookmark not found"));

        bookmarkRepository.delete(bookmark);
        log.info("Bookmark removed for user: {}, question: {}", userId, questionId);
    }

    public boolean isBookmarked(String userId, String questionId) {
        return bookmarkRepository.existsByUserIdAndQuestionId(userId, questionId);
    }

    public PageResponse<Bookmark> getUserBookmarks(String userId, Pageable pageable) {
        Page<Bookmark> bookmarks = bookmarkRepository.findByUserId(userId, pageable);
        return PageResponseMapper.toPageResponse(bookmarks);
    }
}
