package com.hireready.dto.interview;

import com.hireready.entity.enums.DifficultyLevel;
import com.hireready.entity.enums.QuestionCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateQuestionsRequest {

    @NotNull(message = "Category is required")
    private QuestionCategory category;

    private String topic;

    @Builder.Default
    private DifficultyLevel difficulty = DifficultyLevel.MEDIUM;

    private String companyName;

    @Builder.Default
    @Min(1)
    @Max(10)
    private Integer count = 3;
}
