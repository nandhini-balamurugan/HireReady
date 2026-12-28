package com.hireready.service;

import com.hireready.dto.interview.GenerateQuestionsRequest;
import com.hireready.dto.interview.InterviewQuestionResponse;
import com.hireready.dto.interview.InterviewResultResponse;
import com.hireready.dto.interview.SubmitAttemptRequest;
import com.hireready.entity.enums.DifficultyLevel;
import com.hireready.entity.enums.QuestionCategory;

import java.util.List;
import java.util.Map;

public interface InterviewService {
    List<InterviewQuestionResponse> getQuestions(
            String studentEmail, QuestionCategory category, String topic, DifficultyLevel difficulty, String company);
    List<InterviewQuestionResponse> generateQuestions(String studentEmail, GenerateQuestionsRequest request);
    InterviewResultResponse submitAttempt(String studentEmail, SubmitAttemptRequest request);
    List<InterviewResultResponse> getAttemptHistory(String studentEmail);
    Map<String, Object> getPrepStats(String studentEmail);
}
