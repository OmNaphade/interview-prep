package com.interviewhub.repository;

import com.interviewhub.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {
    List<ChatMessage> findBySessionIdOrderByCreatedAtAsc(String sessionId);
    
    Page<ChatMessage> findBySessionId(String sessionId, Pageable pageable);
    
    Long countBySessionId(String sessionId);
}

