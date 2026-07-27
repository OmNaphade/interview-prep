package com.interviewhub.repository;

import com.interviewhub.entity.Bookmark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, String> {
    Page<Bookmark> findByUserId(String userId, Pageable pageable);
    
    Optional<Bookmark> findByUserIdAndQuestionId(String userId, String questionId);
    
    boolean existsByUserIdAndQuestionId(String userId, String questionId);
    
    Long countByUserId(String userId);
}

