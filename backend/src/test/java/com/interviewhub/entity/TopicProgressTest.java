package com.interviewhub.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("TopicProgress Entity Tests")
class TopicProgressTest {

    private TopicProgress progress;

    @BeforeEach
    void setUp() {
        progress = new TopicProgress();
        progress.setTopic("dsa");
        progress.setQuestionsAttempted(0);
        progress.setQuestionsCorrect(0);
    }

    @Test
    @DisplayName("computeProficiencyScore - should return 0 when no questions attempted")
    void computeProficiencyScore_NoAttempts() {
        assertThat(progress.computeProficiencyScore()).isEqualTo(0);
    }

    @Test
    @DisplayName("computeProficiencyScore - should calculate percentage correctly")
    void computeProficiencyScore_WithAttempts() {
        progress.setQuestionsAttempted(10);
        progress.setQuestionsCorrect(8);
        assertThat(progress.computeProficiencyScore()).isEqualTo(80);
    }

    @Test
    @DisplayName("computeProficiencyLevel - should return beginner for score < 50")
    void computeProficiencyLevel_Beginner() {
        progress.setQuestionsAttempted(10);
        progress.setQuestionsCorrect(3);
        assertThat(progress.computeProficiencyLevel()).isEqualTo("beginner");
    }

    @Test
    @DisplayName("computeProficiencyLevel - should return intermediate for score 50-79")
    void computeProficiencyLevel_Intermediate() {
        progress.setQuestionsAttempted(10);
        progress.setQuestionsCorrect(6);
        assertThat(progress.computeProficiencyLevel()).isEqualTo("intermediate");
    }

    @Test
    @DisplayName("computeProficiencyLevel - should return advanced for score >= 80")
    void computeProficiencyLevel_Advanced() {
        progress.setQuestionsAttempted(10);
        progress.setQuestionsCorrect(8);
        assertThat(progress.computeProficiencyLevel()).isEqualTo("advanced");
    }

    @Test
    @DisplayName("markStepDone - should add step to completedSteps")
    void markStepDone_NewStep() {
        progress.markStepDone("theory");
        assertThat(progress.getCompletedSteps()).isEqualTo("theory");
    }

    @Test
    @DisplayName("markStepDone - should not duplicate steps")
    void markStepDone_NoDuplicate() {
        progress.markStepDone("theory");
        progress.markStepDone("theory");
        assertThat(progress.getCompletedSteps()).isEqualTo("theory");
    }

    @Test
    @DisplayName("markStepDone - should append multiple steps with comma")
    void markStepDone_MultipleSteps() {
        progress.markStepDone("theory");
        progress.markStepDone("coding");
        assertThat(progress.getCompletedSteps()).contains("theory");
        assertThat(progress.getCompletedSteps()).contains("coding");
    }

    @Test
    @DisplayName("markStepPending - should remove step from completedSteps")
    void markStepPending_RemovesStep() {
        progress.setCompletedSteps("theory,coding,interview");
        progress.markStepPending("coding");
        assertThat(progress.getCompletedSteps()).doesNotContain("coding");
        assertThat(progress.getCompletedSteps()).contains("theory");
        assertThat(progress.getCompletedSteps()).contains("interview");
    }

    @Test
    @DisplayName("isStepDone - should return true for completed step")
    void isStepDone_True() {
        progress.setCompletedSteps("theory,coding");
        assertThat(progress.isStepDone("theory")).isTrue();
        assertThat(progress.isStepDone("coding")).isTrue();
    }

    @Test
    @DisplayName("isStepDone - should return false for incomplete step")
    void isStepDone_False() {
        progress.setCompletedSteps("theory");
        assertThat(progress.isStepDone("coding")).isFalse();
    }
}
