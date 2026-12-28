package com.hireready.dto.interview;

import com.hireready.entity.enums.SelfConfidence;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitAttemptRequest {
    @NotNull(message = "Question ID is required")
    private Long questionId;

    private String studentAnswer;
    private SelfConfidence selfConfidence;
}
