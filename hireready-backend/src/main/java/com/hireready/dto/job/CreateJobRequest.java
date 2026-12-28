package com.hireready.dto.job;

import com.hireready.entity.enums.JobStatus;
import com.hireready.entity.enums.JobType;
import com.hireready.entity.enums.WorkMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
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
public class CreateJobRequest {

    @NotBlank(message = "Job title is required")
    @Size(max = 150)
    private String title;

    @NotBlank(message = "Job description is required")
    private String description;

    @NotBlank(message = "Job location is required")
    @Size(max = 120)
    private String location;

    @Builder.Default
    private WorkMode workMode = WorkMode.ONSITE;

    @Builder.Default
    private JobType jobType = JobType.FULL_TIME;

    @DecimalMin(value = "0.0")
    private BigDecimal salaryMin;

    @DecimalMin(value = "0.0")
    private BigDecimal salaryMax;

    @Builder.Default
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "10.0")
    private BigDecimal minCgpa = BigDecimal.ZERO;

    private List<String> eligibleBranches;
    private List<Integer> eligibleGradYears;
    private LocalDate applicationDeadline;

    @Builder.Default
    private JobStatus status = JobStatus.OPEN;

    @Valid
    @NotEmpty(message = "At least one required skill must be specified")
    private List<JobRequirementRequest> requirements;
}
