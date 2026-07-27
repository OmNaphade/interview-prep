package com.interviewhub.repository;

import com.interviewhub.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, String> {
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);
    
    void deleteByExpiresAtBefore(LocalDateTime expiresAt);
    
    void deleteByUserIdAndUsedAtIsNotNull(String userId);
}

