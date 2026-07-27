package com.interviewhub.repository;

import com.interviewhub.entity.DocumentChunk;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, String> {
    List<DocumentChunk> findByDocumentId(String documentId);
    
    Page<DocumentChunk> findByDocumentId(String documentId, Pageable pageable);
    
    @Query("SELECT dc FROM DocumentChunk dc WHERE dc.document.id = :documentId ORDER BY dc.chunkIndex")
    List<DocumentChunk> findByDocumentIdOrderByIndex(@Param("documentId") String documentId);
    
    Long countByDocumentId(String documentId);
}

