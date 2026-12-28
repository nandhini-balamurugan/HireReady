package com.hireready.dto.job;

import com.hireready.entity.enums.RequirementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobRequirementResponse {
    private Long skillId;
    private String skillName;
    private String canonicalKey;
    private String skillFamily;
    private RequirementType requirementType;
    private BigDecimal weight;
}
