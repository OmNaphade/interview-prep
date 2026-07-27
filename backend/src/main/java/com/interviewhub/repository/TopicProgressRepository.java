package com.interviewhub.repository;

import com.interviewhub.entity.TopicProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TopicProgressRepository extends JpaRepository<TopicProgress, String> {
    List<TopicProgress> findByUserId(String userId);
    
    Optional<TopicProgress> findByUserIdAndTopic(String userId, String topic);
    
    Long countByUserId(String userId);
}

