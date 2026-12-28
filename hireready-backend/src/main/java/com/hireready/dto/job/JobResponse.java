package com.hireready.dto.job;

import com.hireready.entity.enums.JobStatus;
import com.hireready.entity.enums.JobType;
import com.hireready.entity.enums.WorkMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {
    private Long id;
    private Long recruiterId;
    private String companyName;
    private String companyIndustry;
    private String companyWebsite;
    private String title;
    private String description;
    private String location;
    private WorkMode workMode;
    private JobType jobType;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private BigDecimal minCgpa;
    private List<String> eligibleBranches;
    private List<Integer> eligibleGradYears;
    private LocalDate applicationDeadline;
    private JobStatus status;
    private List<JobRequirementResponse> requirements;
    private long applicantCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
