package com.interviewhub.repository;

import com.interviewhub.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, String> {
    Page<Question> findByUserId(String userId, Pageable pageable);
    
    Page<Question> findByCategory(String category, Pageable pageable);
    
    Page<Question> findByCategoryAndDifficulty(String category, String difficulty, Pageable pageable);
    
    List<Question> findByDocumentId(String documentId);
    
    Long countByUserId(String userId);
}

