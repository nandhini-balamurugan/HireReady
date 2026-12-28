package com.hireready.dto.common;

import com.hireready.entity.enums.SkillCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillDto {
    private Long id;
    private String name;
    private String canonicalKey;
    private SkillCategory category;
    private String skillFamily;
}
