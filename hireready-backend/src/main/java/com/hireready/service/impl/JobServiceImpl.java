package com.hireready.service.impl;

import com.hireready.common.JsonHelper;
import com.hireready.common.exception.ResourceNotFoundException;
import com.hireready.dto.job.JobRequirementResponse;
import com.hireready.dto.job.JobResponse;
import com.hireready.entity.Job;
import com.hireready.entity.enums.JobStatus;
import com.hireready.repository.ApplicationRepository;
import com.hireready.repository.JobRepository;
import com.hireready.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final JsonHelper jsonHelper;

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> getOpenJobs(String keyword, String location, Long skillId) {
        String kw = keyword == null ? null : keyword.trim().toLowerCase();
        String loc = location == null ? null : location.trim().toLowerCase();

        return jobRepository.findByStatusOrderByCreatedAtDesc(JobStatus.OPEN).stream()
                .filter(j -> kw == null || kw.isEmpty()
                        || j.getTitle().toLowerCase().contains(kw)
                        || j.getDescription().toLowerCase().contains(kw)
                        || j.getRecruiter().getCompanyName().toLowerCase().contains(kw))
                .filter(j -> loc == null || loc.isEmpty()
                        || j.getLocation().toLowerCase().contains(loc))
                .filter(j -> skillId == null || j.getRequirements().stream()
                        .anyMatch(r -> r.getSkill().getId().equals(skillId)))
                .map(this::toJobResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
        return toJobResponse(job);
    }

    @Override
    public JobResponse toJobResponse(Job job) {
        List<JobRequirementResponse> reqs = job.getRequirements().stream()
                .map(r -> JobRequirementResponse.builder()
                        .skillId(r.getSkill().getId())
                        .skillName(r.getSkill().getName())
                        .canonicalKey(r.getSkill().getCanonicalKey())
                        .skillFamily(r.getSkill().getSkillFamily())
                        .requirementType(r.getRequirementType())
                        .weight(r.getWeight())
                        .build())
                .toList();

        return JobResponse.builder()
                .id(job.getId())
                .recruiterId(job.getRecruiter().getId())
                .companyName(job.getRecruiter().getCompanyName())
                .companyIndustry(job.getRecruiter().getIndustry())
                .companyWebsite(job.getRecruiter().getCompanyWebsite())
                .title(job.getTitle())
                .description(job.getDescription())
                .location(job.getLocation())
                .workMode(job.getWorkMode())
                .jobType(job.getJobType())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .minCgpa(job.getMinCgpa())
                .eligibleBranches(jsonHelper.toStringList(job.getEligibleBranches()))
                .eligibleGradYears(jsonHelper.toIntList(job.getEligibleGradYears()))
                .applicationDeadline(job.getApplicationDeadline())
                .status(job.getStatus())
                .requirements(reqs)
                .applicantCount(applicationRepository.countByJobId(job.getId()))
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }
}
