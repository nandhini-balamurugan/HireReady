package com.hireready.controller;

import com.hireready.common.ApiResponse;
import com.hireready.dto.interview.GenerateQuestionsRequest;
import com.hireready.dto.interview.InterviewQuestionResponse;
import com.hireready.dto.interview.InterviewResultResponse;
import com.hireready.dto.interview.SubmitAttemptRequest;
import com.hireready.entity.enums.DifficultyLevel;
import com.hireready.entity.enums.QuestionCategory;
import com.hireready.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/student/interview")
@RequiredArgsConstructor
@Tag(name = "AI Interview Prep", description = "Technical, resume-based, company-specific, and aptitude practice")
public class InterviewController {

    private final InterviewService interviewService;

    @GetMapping("/questions")
    @Operation(summary = "Browse curated and personalized interview questions")
    public ApiResponse<List<InterviewQuestionResponse>> listQuestions(
            Authentication auth,
            @RequestParam(required = false) QuestionCategory category,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) DifficultyLevel difficulty,
            @RequestParam(required = false) String company) {
        return ApiResponse.ok(interviewService.getQuestions(auth.getName(), category, topic, difficulty, company));
    }

    @PostMapping("/generate")
    @Operation(summary = "Generate interview questions using AI (LLM or local template fallback)")
    public ResponseEntity<ApiResponse<List<InterviewQuestionResponse>>> generateQuestions(
            Authentication auth, @Valid @RequestBody GenerateQuestionsRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Interview questions generated",
                        interviewService.generateQuestions(auth.getName(), request)));
    }

    @PostMapping("/attempt")
    @Operation(summary = "Submit an answer or self-assessment for a practice question")
    public ResponseEntity<ApiResponse<InterviewResultResponse>> submitAttempt(
            Authentication auth, @Valid @RequestBody SubmitAttemptRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Attempt recorded",
                        interviewService.submitAttempt(auth.getName(), request)));
    }

    @GetMapping("/history")
    @Operation(summary = "View interview practice attempt history")
    public ApiResponse<List<InterviewResultResponse>> history(Authentication auth) {
        return ApiResponse.ok(interviewService.getAttemptHistory(auth.getName()));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get interview prep accuracy and score statistics")
    public ApiResponse<Map<String, Object>> stats(Authentication auth) {
        return ApiResponse.ok(interviewService.getPrepStats(auth.getName()));
    }
}
