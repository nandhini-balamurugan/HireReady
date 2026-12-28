package com.hireready.dto.interview;

import com.hireready.entity.enums.DifficultyLevel;
import com.hireready.entity.enums.QuestionCategory;
import com.hireready.entity.enums.QuestionSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewQuestionResponse {
    private Long id;
    private QuestionCategory category;
    private String topic;
    private String companyName;
    private DifficultyLevel difficulty;
    private String questionText;
    private List<String> options;
    private String correctOption;
    private String sampleAnswer;
    private String explanation;
    private QuestionSource source;
    private LocalDateTime createdAt;
}
