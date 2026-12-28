package com.hireready.dto.job;

import com.hireready.entity.enums.RequirementType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobRequirementRequest {

    @NotNull(message = "Skill ID is required")
    private Long skillId;

    @Builder.Default
    private RequirementType requirementType = RequirementType.REQUIRED;

    @Builder.Default
    @DecimalMin(value = "0.1", message = "Weight must be positive")
    private BigDecimal weight = BigDecimal.ONE;
}
