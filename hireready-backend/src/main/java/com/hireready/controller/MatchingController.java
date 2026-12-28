package com.hireready.controller;

import com.hireready.ai.JobMatchingEngine;
import com.hireready.common.ApiResponse;
import com.hireready.common.exception.ResourceNotFoundException;
import com.hireready.dto.matching.JobMatchResponse;
import com.hireready.entity.*;
import com.hireready.entity.enums.JobStatus;
import com.hireready.entity.enums.RecommendationPriority;
import com.hireready.entity.enums.RecommendationStatus;
import com.hireready.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/student/matching")
@RequiredArgsConstructor
@Tag(name = "Intelligent Job Matching", description = "Skill-gap analysis and ranked job compatibility recommendations")
public class MatchingController {

    private final StudentProfileRepository studentProfileRepository;
    private final ResumeRepository resumeRepository;
    private final ExtractedSkillRepository extractedSkillRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final SkillRepository skillRepository;
    private final SkillRecommendationRepository recommendationRepository;
    private final JobMatchingEngine matchingEngine;

    @GetMapping("/jobs")
    @Transactional(readOnly = true)
    @Operation(summary = "Rank all open jobs by compatibility score with the student's active resume")
    public ApiResponse<List<JobMatchResponse>> getRankedJobs(Authentication auth) {
        StudentProfile student = getStudent(auth.getName());
        List<Skill> studentSkills = getActiveSkills(student.getId());
        Set<Long> appliedJobIds = new HashSet<>();
        applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId())
                .forEach(a -> appliedJobIds.add(a.getJob().getId()));

        List<JobMatchResponse> ranked = jobRepository.findByStatusOrderByCreatedAtDesc(JobStatus.OPEN).stream()
                .map(job -> {
                    JobMatchResponse res = matchingEngine.evaluate(student, studentSkills, job);
                    res.setAlreadyApplied(appliedJobIds.contains(job.getId()));
                    return res;
                })
                .sorted(Comparator.comparing(JobMatchResponse::getWeightedScore).reversed()
                        .thenComparing(JobMatchResponse::getExactMatchScore).reversed())
                .toList();

        return ApiResponse.ok(ranked);
    }

    @GetMapping("/jobs/{jobId}")
    @Transactional(readOnly = true)
    @Operation(summary = "Get detailed match breakdown for a single job")
    public ApiResponse<JobMatchResponse> getJobMatch(Authentication auth, @PathVariable Long jobId) {
        StudentProfile student = getStudent(auth.getName());
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        JobMatchResponse res = matchingEngine.evaluate(student, getActiveSkills(student.getId()), job);
        res.setAlreadyApplied(applicationRepository.existsByJobIdAndStudentId(jobId, student.getId()));
        return ApiResponse.ok(res);
    }

    @PostMapping("/jobs/{jobId}/generate-recommendations")
    @Transactional
    @Operation(summary = "Create learning recommendations for skills missing on a target job")
    public ApiResponse<Map<String, Object>> generateRecommendations(Authentication auth, @PathVariable Long jobId) {
        StudentProfile student = getStudent(auth.getName());
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        JobMatchResponse match = matchingEngine.evaluate(student, getActiveSkills(student.getId()), job);

        int created = 0;
        for (Long skillId : match.getMissingSkillIds()) {
            if (recommendationRepository.findByStudentIdAndSkillId(student.getId(), skillId).isPresent()) {
                continue;
            }
            Skill skill = skillRepository.findById(skillId).orElse(null);
            if (skill == null) continue;
            recommendationRepository.save(SkillRecommendation.builder()
                    .student(student)
                    .skill(skill)
                    .sourceJob(job)
                    .priority(RecommendationPriority.HIGH)
                    .reason("Required for " + job.getTitle() + " at " + job.getRecruiter().getCompanyName())
                    .learningPlan("1. Study core concepts of " + skill.getName()
                            + ". 2. Build a mini-project applying it. 3. Practice 5+ " + skill.getName()
                            + " interview questions in HireReady.")
                    .status(RecommendationStatus.PENDING)
                    .build());
            created++;
        }
        return ApiResponse.ok("Skill recommendations updated", Map.of("created", created, "missingSkills", match.getMissingSkills()));
    }

    private StudentProfile getStudent(String email) {
        return studentProfileRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
    }

    private List<Skill> getActiveSkills(Long studentId) {
        return resumeRepository.findFirstByStudentIdAndIsActiveTrueOrderByUploadedAtDesc(studentId)
                .map(r -> extractedSkillRepository.findByResumeId(r.getId()).stream()
                        .map(ExtractedSkill::getSkill).toList())
                .orElse(List.of());
    }
}
