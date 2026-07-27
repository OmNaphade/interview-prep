package com.interviewhub.service;

import com.interviewhub.entity.User;
import com.interviewhub.exception.ResourceNotFoundException;
import com.interviewhub.exception.UnauthorizedException;
import com.interviewhub.repository.PasswordResetTokenRepository;
import com.interviewhub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PasswordService Tests")
class PasswordServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private PasswordService passwordService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("user-123");
        testUser.setEmail("test@example.com");
        testUser.setPasswordHash("$2b$current-hash");
    }

    @Test
    @DisplayName("changePassword - should update password when current is correct")
    void changePassword_Success() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("current-pass", "$2b$current-hash")).thenReturn(true);
        when(passwordEncoder.encode("new-pass")).thenReturn("$2b$new-hash");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        assertThatCode(() -> passwordService.changePassword("user-123", "current-pass", "new-pass"))
                .doesNotThrowAnyException();

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("new-pass");
    }

    @Test
    @DisplayName("changePassword - should throw when current password is wrong")
    void changePassword_WrongCurrentPassword() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrong-pass", "$2b$current-hash")).thenReturn(false);

        assertThatThrownBy(() -> passwordService.changePassword("user-123", "wrong-pass", "new-pass"))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("incorrect");
    }

    @Test
    @DisplayName("changePassword - should throw when user not found")
    void changePassword_UserNotFound() {
        when(userRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passwordService.changePassword("unknown", "pass", "new-pass"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("initiatePasswordReset - should save reset token")
    void initiatePasswordReset_Success() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed-token");

        assertThatCode(() -> passwordService.initiatePasswordReset("test@example.com"))
                .doesNotThrowAnyException();

        verify(passwordResetTokenRepository).save(any());
    }

    @Test
    @DisplayName("initiatePasswordReset - should throw when email not found")
    void initiatePasswordReset_UserNotFound() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passwordService.initiatePasswordReset("unknown@example.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
