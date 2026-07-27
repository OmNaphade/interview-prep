package com.interviewhub.repository;

import com.interviewhub.entity.InterviewSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, String> {
    Page<InterviewSession> findByUserId(String userId, Pageable pageable);
    
    Optional<InterviewSession> findByIdAndUserId(String id, String userId);
    
    List<InterviewSession> findByUserIdAndStatus(String userId, String status);
    
    Long countByUserId(String userId);
}

