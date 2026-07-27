package com.interviewhub.service;

import com.interviewhub.entity.Question;
import com.interviewhub.entity.User;
import com.interviewhub.exception.ResourceNotFoundException;
import com.interviewhub.repository.QuestionRepository;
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
@DisplayName("QuestionService Tests")
class QuestionServiceTest {

    @Mock private QuestionRepository questionRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private QuestionService questionService;

    private User testUser;
    private Question testQuestion;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("user-123");

        testQuestion = new Question();
        testQuestion.setId("q-123");
        testQuestion.setUser(testUser);
        testQuestion.setQuestionText("What is a binary tree?");
        testQuestion.setAnswerText("A tree with at most 2 children per node.");
        testQuestion.setCategory("dsa");
        testQuestion.setDifficulty("medium");
    }

    @Test
    @DisplayName("createQuestion - should create and save question")
    void createQuestion_Success() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(questionRepository.save(any(Question.class))).thenReturn(testQuestion);

        Question result = questionService.createQuestion("user-123", "What is a binary tree?",
                "A tree...", "dsa", "medium");

        assertThat(result.getId()).isEqualTo("q-123");
        assertThat(result.getCategory()).isEqualTo("dsa");
        verify(questionRepository).save(any(Question.class));
    }

    @Test
    @DisplayName("getQuestionById - should return question")
    void getQuestionById_Success() {
        when(questionRepository.findById("q-123")).thenReturn(Optional.of(testQuestion));

        Question result = questionService.getQuestionById("q-123");

        assertThat(result.getQuestionText()).isEqualTo("What is a binary tree?");
    }

    @Test
    @DisplayName("getQuestionById - should throw when not found")
    void getQuestionById_NotFound() {
        when(questionRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> questionService.getQuestionById("missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("deleteQuestion - should delete question owned by user")
    void deleteQuestion_Success() {
        when(questionRepository.findById("q-123")).thenReturn(Optional.of(testQuestion));

        questionService.deleteQuestion("q-123", "user-123");

        verify(questionRepository).delete(testQuestion);
    }

    @Test
    @DisplayName("deleteQuestion - should throw when user does not own question")
    void deleteQuestion_NotOwner() {
        when(questionRepository.findById("q-123")).thenReturn(Optional.of(testQuestion));

        assertThatThrownBy(() -> questionService.deleteQuestion("q-123", "other-user"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
