package com.hireready.controller;

import com.hireready.common.ApiResponse;
import com.hireready.dto.common.SkillDto;
import com.hireready.repository.SkillRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skills")
@RequiredArgsConstructor
@Tag(name = "Skills Catalog", description = "Master technical skills catalog for job requirements and matching")
public class SkillController {

    private final SkillRepository skillRepository;

    @GetMapping
    @Operation(summary = "List all normalized skills")
    public ApiResponse<List<SkillDto>> listSkills() {
        List<SkillDto> list = skillRepository.findAll().stream()
                .map(s -> SkillDto.builder()
                        .id(s.getId())
                        .name(s.getName())
                        .canonicalKey(s.getCanonicalKey())
                        .category(s.getCategory())
                        .skillFamily(s.getSkillFamily())
                        .build())
                .toList();
        return ApiResponse.ok(list);
    }
}
