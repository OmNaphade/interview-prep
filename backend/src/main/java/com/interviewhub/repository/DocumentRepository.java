package com.interviewhub.repository;

import com.interviewhub.entity.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, String> {
    Page<Document> findByUserId(String userId, Pageable pageable);
    
    Optional<Document> findByUserIdAndFileHash(String userId, String fileHash);
    
    Long countByUserId(String userId);
    
    Long countByUserIdAndStatus(String userId, String status);
}

