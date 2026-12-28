package com.hireready.dto.student;

import com.hireready.entity.enums.RecommendationPriority;
import com.hireready.entity.enums.RecommendationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponse {
    private Long id;
    private Long skillId;
    private String skillName;
    private Long sourceJobId;
    private String sourceJobTitle;
    private RecommendationPriority priority;
    private String reason;
    private String learningPlan;
    private Object resourceLinks;
    private RecommendationStatus status;
    private LocalDateTime createdAt;
}
