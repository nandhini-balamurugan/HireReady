package com.hireready.dto.resume;

import com.hireready.entity.enums.ProficiencyHint;
import com.hireready.entity.enums.SkillCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtractedSkillResponse {
    private Long id;
    private Long skillId;
    private String skillName;
    private String canonicalKey;
    private SkillCategory category;
    private String skillFamily;
    private ProficiencyHint proficiencyHint;
    private BigDecimal confidenceScore;
    private Boolean isManualOverride;
}
