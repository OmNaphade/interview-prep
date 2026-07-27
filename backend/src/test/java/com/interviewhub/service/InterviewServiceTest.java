package com.interviewhub.service;

import com.interviewhub.entity.InterviewSession;
import com.interviewhub.entity.TopicProgress;
import com.interviewhub.entity.User;
import com.interviewhub.exception.ResourceNotFoundException;
import com.interviewhub.repository.InterviewSessionRepository;
import com.interviewhub.repository.TopicProgressRepository;
import com.interviewhub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InterviewService Tests")
class InterviewServiceTest {

    @Mock private InterviewSessionRepository interviewSessionRepository;
    @Mock private TopicProgressRepository topicProgressRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private InterviewService interviewService;

    private User testUser;
    private InterviewSession testSession;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("user-123");

        testSession = new InterviewSession();
        testSession.setId("session-123");
        testSession.setUser(testUser);
        testSession.setTopic("dsa");
        testSession.setDifficulty("easy");
        testSession.setStatus("active");
        testSession.setTotalQuestions(0);
        testSession.setCorrectAnswers(0);
    }

    @Test
    @DisplayName("startInterview - should create active interview session")
    void startInterview_Success() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(interviewSessionRepository.save(any(InterviewSession.class))).thenReturn(testSession);

        InterviewSession result = interviewService.startInterview("user-123", "dsa", "easy");

        assertThat(result.getStatus()).isEqualTo("active");
        assertThat(result.getTopic()).isEqualTo("dsa");
        verify(interviewSessionRepository).save(any(InterviewSession.class));
    }

    @Test
    @DisplayName("startInterview - should throw when user not found")
    void startInterview_UserNotFound() {
        when(userRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> interviewService.startInterview("unknown", "dsa", "easy"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("updateStepProgress - should mark step as done in new TopicProgress")
    void updateStepProgress_NewEntry() {
        when(topicProgressRepository.findByUserIdAndTopic("user-123", "dsa"))
                .thenReturn(Optional.empty());
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(topicProgressRepository.save(any(TopicProgress.class))).thenAnswer(inv -> inv.getArgument(0));

        TopicProgress result = interviewService.updateStepProgress("user-123", "dsa", "theory", "done");

        assertThat(result.getCompletedSteps()).contains("theory");
        verify(topicProgressRepository).save(any(TopicProgress.class));
    }

    @Test
    @DisplayName("updateStepProgress - should add step to existing TopicProgress")
    void updateStepProgress_ExistingEntry() {
        TopicProgress existing = new TopicProgress();
        existing.setTopic("dsa");
        existing.setCompletedSteps("theory");

        when(topicProgressRepository.findByUserIdAndTopic("user-123", "dsa"))
                .thenReturn(Optional.of(existing));
        when(topicProgressRepository.save(any(TopicProgress.class))).thenAnswer(inv -> inv.getArgument(0));

        TopicProgress result = interviewService.updateStepProgress("user-123", "dsa", "coding", "done");

        assertThat(result.getCompletedSteps()).contains("theory");
        assertThat(result.getCompletedSteps()).contains("coding");
    }

    @Test
    @DisplayName("updateStepProgress - should remove step when status is pending")
    void updateStepProgress_MarkPending() {
        TopicProgress existing = new TopicProgress();
        existing.setTopic("dsa");
        existing.setCompletedSteps("theory,coding");

        when(topicProgressRepository.findByUserIdAndTopic("user-123", "dsa"))
                .thenReturn(Optional.of(existing));
        when(topicProgressRepository.save(any(TopicProgress.class))).thenAnswer(inv -> inv.getArgument(0));

        TopicProgress result = interviewService.updateStepProgress("user-123", "dsa", "coding", "pending");

        assertThat(result.getCompletedSteps()).doesNotContain("coding");
        assertThat(result.getCompletedSteps()).contains("theory");
    }
}
