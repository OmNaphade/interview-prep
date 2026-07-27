package com.interviewhub.service;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.Question;
import com.interviewhub.entity.User;
import com.interviewhub.exception.ResourceNotFoundException;
import com.interviewhub.repository.QuestionRepository;
import com.interviewhub.repository.UserRepository;
import com.interviewhub.util.PageResponseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuestionService {
    private static final Logger log = LoggerFactory.getLogger(QuestionService.class);
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    @Autowired
    public QuestionService(QuestionRepository questionRepository, UserRepository userRepository) {
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    public Question createQuestion(String userId, String questionText, String answerText,
                                   String category, String difficulty) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Question question = new Question();
        question.setUser(user);
        question.setQuestionText(questionText);
        question.setAnswerText(answerText);
        question.setCategory(category);
        question.setDifficulty(difficulty);

        Question savedQuestion = questionRepository.save(question);
        log.info("Question created by user: {}", userId);
        return savedQuestion;
    }

    public PageResponse<Question> getUserQuestions(String userId, Pageable pageable) {
        Page<Question> questions = questionRepository.findByUserId(userId, pageable);
        return PageResponseMapper.toPageResponse(questions);
    }

    public PageResponse<Question> getQuestionsByCategory(String category, Pageable pageable) {
        Page<Question> questions = questionRepository.findByCategory(category, pageable);
        return PageResponseMapper.toPageResponse(questions);
    }

    public PageResponse<Question> getQuestionsByCategoryAndDifficulty(String category, String difficulty, Pageable pageable) {
        Page<Question> questions = questionRepository.findByCategoryAndDifficulty(category, difficulty, pageable);
        return PageResponseMapper.toPageResponse(questions);
    }

    public Question getQuestionById(String questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
    }

    public Question updateQuestion(String questionId, String userId, String questionText,
                                   String answerText, String category, String difficulty) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        if (!question.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Question not found");
        }

        if (questionText != null) question.setQuestionText(questionText);
        if (answerText != null) question.setAnswerText(answerText);
        if (category != null) question.setCategory(category);
        if (difficulty != null) question.setDifficulty(difficulty);

        Question updatedQuestion = questionRepository.save(question);
        log.info("Question updated: {}", questionId);
        return updatedQuestion;
    }

    public void deleteQuestion(String questionId, String userId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        if (!question.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Question not found");
        }

        questionRepository.delete(question);
        log.info("Question deleted: {}", questionId);
    }
}
