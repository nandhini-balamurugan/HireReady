package com.hireready.dto.resume;

import com.hireready.entity.enums.AnalysisSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeResponse {
    private Long id;
    private Long studentId;
    private String originalFilename;
    private Long fileSizeBytes;
    private Object education;
    private Object projects;
    private Object experience;
    private Object certifications;
    private Integer qualityScore;
    private Object qualityReport;
    private AnalysisSource analysisSource;
    private Boolean isActive;
    private List<ExtractedSkillResponse> skills;
    private LocalDateTime uploadedAt;
}
