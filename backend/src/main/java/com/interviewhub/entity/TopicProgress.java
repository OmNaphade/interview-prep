package com.interviewhub.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "topic_progress", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "topic"}))
public class TopicProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "topic")
    private String topic;

    @Column(name = "questions_attempted")
    private Integer questionsAttempted = 0;

    @Column(name = "questions_correct")
    private Integer questionsCorrect = 0;

    @Column(name = "proficiency_level")
    private String proficiencyLevel;

    /** Comma-separated list of completed steps, e.g. "theory,coding,interview" */
    @Column(name = "completed_steps", length = 500)
    private String completedSteps = "";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public TopicProgress() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public Integer getQuestionsAttempted() { return questionsAttempted; }
    public void setQuestionsAttempted(Integer questionsAttempted) { this.questionsAttempted = questionsAttempted; }
    public Integer getQuestionsCorrect() { return questionsCorrect; }
    public void setQuestionsCorrect(Integer questionsCorrect) { this.questionsCorrect = questionsCorrect; }
    public String getProficiencyLevel() { return proficiencyLevel; }
    public void setProficiencyLevel(String proficiencyLevel) { this.proficiencyLevel = proficiencyLevel; }
    public String getCompletedSteps() { return completedSteps != null ? completedSteps : ""; }
    public void setCompletedSteps(String completedSteps) { this.completedSteps = completedSteps; }

    /** Add a step to completedSteps if not already present */
    public void markStepDone(String stepName) {
        String current = getCompletedSteps();
        if (!current.contains(stepName)) {
            this.completedSteps = current.isEmpty() ? stepName : current + "," + stepName;
        }
    }

    /** Remove a step from completedSteps */
    public void markStepPending(String stepName) {
        String current = getCompletedSteps();
        this.completedSteps = java.util.Arrays.stream(current.split(","))
                .filter(s -> !s.isEmpty() && !s.equals(stepName))
                .collect(java.util.stream.Collectors.joining(","));
    }

    public boolean isStepDone(String stepName) {
        return getCompletedSteps().contains(stepName);
    }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public int computeProficiencyScore() {
        if (questionsAttempted == 0) return 0;
        return (int) ((questionsCorrect * 100.0) / questionsAttempted);
    }

    public String computeProficiencyLevel() {
        int score = computeProficiencyScore();
        if (score >= 80) return "advanced";
        if (score >= 50) return "intermediate";
        return "beginner";
    }
}
