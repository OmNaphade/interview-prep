package com.interviewhub.controller;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.Question;
import com.interviewhub.service.QuestionService;
import com.interviewhub.util.SecurityUtil;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/questions")
public class QuestionController {
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping
    public ResponseEntity<Question> createQuestion(
            @RequestParam String questionText,
            @RequestParam String answerText,
            @RequestParam String category,
            @RequestParam(required = false, defaultValue = "easy") String difficulty) {
        String userId = SecurityUtil.getCurrentUserId();
        Question question = questionService.createQuestion(userId, questionText, answerText, category, difficulty);
        return ResponseEntity.status(HttpStatus.CREATED).body(question);
    }

    @GetMapping("/my-questions")
    public ResponseEntity<PageResponse<Question>> getMyQuestions(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        String userId = SecurityUtil.getCurrentUserId();
        PageResponse<Question> response = questionService.getUserQuestions(userId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<PageResponse<Question>> getByCategory(
            @PathVariable String category,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PageResponse<Question> response = questionService.getQuestionsByCategory(category, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{category}/difficulty/{difficulty}")
    public ResponseEntity<PageResponse<Question>> getByCategoryAndDifficulty(
            @PathVariable String category,
            @PathVariable String difficulty,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PageResponse<Question> response = questionService.getQuestionsByCategoryAndDifficulty(category, difficulty, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{questionId}")
    public ResponseEntity<Question> getQuestion(@PathVariable String questionId) {
        Question question = questionService.getQuestionById(questionId);
        return ResponseEntity.ok(question);
    }

    @PutMapping("/{questionId}")
    public ResponseEntity<Question> updateQuestion(
            @PathVariable String questionId,
            @RequestParam(required = false) String questionText,
            @RequestParam(required = false) String answerText,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty) {
        String userId = SecurityUtil.getCurrentUserId();
        Question question = questionService.updateQuestion(questionId, userId, questionText, answerText, category, difficulty);
        return ResponseEntity.ok(question);
    }

    @DeleteMapping("/{questionId}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable String questionId) {
        String userId = SecurityUtil.getCurrentUserId();
        questionService.deleteQuestion(questionId, userId);
        return ResponseEntity.ok().build();
    }
}
