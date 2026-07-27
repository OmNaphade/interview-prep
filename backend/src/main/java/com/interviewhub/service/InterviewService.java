package com.interviewhub.service;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.InterviewSession;
import com.interviewhub.entity.TopicProgress;
import com.interviewhub.entity.User;
import com.interviewhub.exception.ResourceNotFoundException;
import com.interviewhub.repository.InterviewSessionRepository;
import com.interviewhub.repository.TopicProgressRepository;
import com.interviewhub.repository.UserRepository;
import com.interviewhub.util.PageResponseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class InterviewService {
    private static final Logger log = LoggerFactory.getLogger(InterviewService.class);
    private final InterviewSessionRepository interviewSessionRepository;
    private final TopicProgressRepository topicProgressRepository;
    private final UserRepository userRepository;

    @Autowired
    public InterviewService(InterviewSessionRepository interviewSessionRepository,
                            TopicProgressRepository topicProgressRepository,
                            UserRepository userRepository) {
        this.interviewSessionRepository = interviewSessionRepository;
        this.topicProgressRepository = topicProgressRepository;
        this.userRepository = userRepository;
    }

    public InterviewSession startInterview(String userId, String topic, String difficulty) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        InterviewSession session = new InterviewSession();
        session.setUser(user);
        session.setTopic(topic);
        session.setDifficulty(difficulty);
        session.setStatus("active");
        session.setScore(0.0);
        session.setTotalQuestions(0);
        session.setCorrectAnswers(0);
        session.setStartedAt(LocalDateTime.now());

        return interviewSessionRepository.save(session);
    }

    public InterviewSession getSessionById(String sessionId, String userId) {
        return interviewSessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found"));
    }

    public void updateSessionProgress(String sessionId, String userId, int questionsAttempted, int correctAnswers) {
        InterviewSession session = getSessionById(sessionId, userId);

        session.setTotalQuestions(questionsAttempted);
        session.setCorrectAnswers(correctAnswers);
        session.setScore((correctAnswers * 100.0) / questionsAttempted);

        interviewSessionRepository.save(session);
        log.debug("Interview session progress updated: {}", sessionId);
    }

    public void completeInterview(String sessionId, String userId) {
        InterviewSession session = getSessionById(sessionId, userId);

        session.setStatus("completed");
        session.setEndedAt(LocalDateTime.now());
        interviewSessionRepository.save(session);

        updateTopicProgress(userId, session.getTopic(), session.getTotalQuestions(), session.getCorrectAnswers());

        log.info("Interview session completed: {}", sessionId);
    }

    private void updateTopicProgress(String userId, String topic, int questionsAttempted, int correctAnswers) {
        TopicProgress progress = topicProgressRepository.findByUserIdAndTopic(userId, topic)
                .orElseGet(() -> {
                    TopicProgress tp = new TopicProgress();
                    tp.setUser(userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found")));
                    tp.setTopic(topic);
                    tp.setQuestionsAttempted(0);
                    tp.setQuestionsCorrect(0);
                    return tp;
                });

        progress.setQuestionsAttempted(progress.getQuestionsAttempted() + questionsAttempted);
        progress.setQuestionsCorrect(progress.getQuestionsCorrect() + correctAnswers);
        progress.setProficiencyLevel(progress.computeProficiencyLevel());

        topicProgressRepository.save(progress);
    }

    public List<TopicProgress> getUserProgress(String userId) {
        return topicProgressRepository.findByUserId(userId);
    }

    public TopicProgress updateStepProgress(String userId, String topic, String stepName, String status) {
        TopicProgress progress = topicProgressRepository.findByUserIdAndTopic(userId, topic)
                .orElseGet(() -> {
                    TopicProgress tp = new TopicProgress();
                    tp.setUser(userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found")));
                    tp.setTopic(topic);
                    return tp;
                });

        if ("done".equals(status)) {
            progress.markStepDone(stepName);
        } else {
            progress.markStepPending(stepName);
        }

        TopicProgress saved = topicProgressRepository.save(progress);
        log.debug("Step progress updated: user={}, topic={}, step={}, status={}", userId, topic, stepName, status);
        return saved;
    }

    public PageResponse<InterviewSession> getUserInterviewSessions(String userId, Pageable pageable) {
        Page<InterviewSession> sessions = interviewSessionRepository.findByUserId(userId, pageable);
        return PageResponseMapper.toPageResponse(sessions);
    }
}
