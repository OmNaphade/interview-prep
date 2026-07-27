package com.interviewhub.repository;

import com.interviewhub.entity.ChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, String> {
    Page<ChatSession> findByUserId(String userId, Pageable pageable);
    
    Optional<ChatSession> findByIdAndUserId(String id, String userId);
    
    Long countByUserId(String userId);
}

