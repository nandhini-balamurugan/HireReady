package com.hireready.dto.student;

import com.hireready.entity.enums.RecommendationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateRecommendationStatusRequest {
    @NotNull(message = "Status is required")
    private RecommendationStatus status;
}
