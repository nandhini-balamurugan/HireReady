package com.hireready.dto.interview;

import com.hireready.entity.enums.SelfConfidence;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewResultResponse {
    private Long id;
    private Long questionId;
    private String topic;
    private String questionText;
    private String studentAnswer;
    private Boolean isCorrect;
    private SelfConfidence selfConfidence;
    private BigDecimal scoreAwarded;
    private String feedback;
    private LocalDateTime attemptedAt;
}
