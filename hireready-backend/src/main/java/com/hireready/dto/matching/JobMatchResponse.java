package com.hireready.dto.matching;

import com.hireready.entity.enums.JobType;
import com.hireready.entity.enums.WorkMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobMatchResponse {
    private Long jobId;
    private String title;
    private String companyName;
    private String location;
    private WorkMode workMode;
    private JobType jobType;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private BigDecimal minCgpa;
    private List<String> eligibleBranches;
    private List<Integer> eligibleGradYears;
    private LocalDate applicationDeadline;
    private BigDecimal exactMatchScore;
    private BigDecimal weightedScore;
    private List<String> matchedSkills;
    private List<PartialSkillMatch> partialMatches;
    private List<String> missingSkills;
    private List<Long> missingSkillIds;
    private String formulaExplanation;
    private boolean eligible;
    private List<String> eligibilityNotes;
    private boolean alreadyApplied;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PartialSkillMatch {
        private String requiredSkill;
        private String studentRelatedSkill;
        private double credit;
    }
}
