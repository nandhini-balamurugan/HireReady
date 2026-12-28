package com.hireready.service.impl;

import com.hireready.common.JsonHelper;
import com.hireready.common.exception.BadRequestException;
import com.hireready.common.exception.ResourceNotFoundException;
import com.hireready.dto.job.CreateJobRequest;
import com.hireready.dto.job.JobRequirementRequest;
import com.hireready.dto.job.JobResponse;
import com.hireready.dto.recruiter.*;
import com.hireready.dto.student.StudentProfileResponse;
import com.hireready.entity.*;
import com.hireready.entity.enums.*;
import com.hireready.repository.*;
import com.hireready.service.JobService;
import com.hireready.service.NotificationService;
import com.hireready.service.RecruiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RecruiterServiceImpl implements RecruiterService {

    private final RecruiterProfileRepository recruiterProfileRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;
    private final ApplicationRepository applicationRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ExtractedSkillRepository extractedSkillRepository;
    private final JobService jobService;
    private final NotificationService notificationService;
    private final JsonHelper jsonHelper;

    @Override
    @Transactional(readOnly = true)
    public RecruiterDashboardResponse getDashboard(String email) {
        RecruiterProfile recruiter = getRecruiter(email);
        List<Job> jobs = jobRepository.findByRecruiterIdOrderByCreatedAtDesc(recruiter.getId());
        List<Application> apps = applicationRepository.findByJobRecruiterIdOrderByAppliedAtDesc(recruiter.getId());

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            long count = apps.stream().filter(a -> a.getStatus() == s).count();
            if (count > 0) {
                byStatus.put(s.name(), count);
            }
        }

        return RecruiterDashboardResponse.builder()
                .profile(toProfileResponse(recruiter))
                .approvalStatus(recruiter.getApprovalStatus())
                .totalJobs(jobs.size())
                .openJobs(jobs.stream().filter(j -> j.getStatus() == JobStatus.OPEN).count())
                .totalApplicants(apps.size())
                .applicantsByStatus(byStatus)
                .unreadNotifications(notificationService.getUnreadCount(email))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public RecruiterProfileResponse getProfile(String email) {
        return toProfileResponse(getRecruiter(email));
    }

    @Override
    @Transactional
    public RecruiterProfileResponse updateProfile(String email, UpdateRecruiterProfileRequest req) {
        RecruiterProfile recruiter = getRecruiter(email);
        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            User user = recruiter.getUser();
            user.setFullName(req.getFullName().trim());
            userRepository.save(user);
        }
        recruiter.setCompanyName(req.getCompanyName().trim());
        recruiter.setCompanyWebsite(req.getCompanyWebsite());
        recruiter.setIndustry(req.getIndustry());
        recruiter.setCompanySize(req.getCompanySize());
        recruiter.setLocation(req.getLocation());
        recruiter.setDesignation(req.getDesignation());
        recruiter.setCompanyDescription(req.getCompanyDescription());
        return toProfileResponse(recruiterProfileRepository.save(recruiter));
    }

    @Override
    @Transactional
    public JobResponse createJob(String email, CreateJobRequest req) {
        RecruiterProfile recruiter = getApprovedRecruiter(email);
        Job job = Job.builder()
                .recruiter(recruiter)
                .title(req.getTitle().trim())
                .description(req.getDescription().trim())
                .location(req.getLocation().trim())
                .workMode(req.getWorkMode() == null ? WorkMode.ONSITE : req.getWorkMode())
                .jobType(req.getJobType() == null ? JobType.FULL_TIME : req.getJobType())
                .salaryMin(req.getSalaryMin())
                .salaryMax(req.getSalaryMax())
                .minCgpa(req.getMinCgpa() == null ? BigDecimal.ZERO : req.getMinCgpa())
                .eligibleBranches(jsonHelper.toJson(req.getEligibleBranches()))
                .eligibleGradYears(jsonHelper.toJson(req.getEligibleGradYears()))
                .applicationDeadline(req.getApplicationDeadline())
                .status(req.getStatus() == null ? JobStatus.OPEN : req.getStatus())
                .build();

        attachRequirements(job, req.getRequirements());
        return jobService.toJobResponse(jobRepository.save(job));
    }

    @Override
    @Transactional
    public JobResponse updateJob(String email, Long jobId, CreateJobRequest req) {
        RecruiterProfile recruiter = getApprovedRecruiter(email);
        Job job = getOwnedJob(recruiter, jobId);
        job.setTitle(req.getTitle().trim());
        job.setDescription(req.getDescription().trim());
        job.setLocation(req.getLocation().trim());
        if (req.getWorkMode() != null) job.setWorkMode(req.getWorkMode());
        if (req.getJobType() != null) job.setJobType(req.getJobType());
        job.setSalaryMin(req.getSalaryMin());
        job.setSalaryMax(req.getSalaryMax());
        if (req.getMinCgpa() != null) job.setMinCgpa(req.getMinCgpa());
        job.setEligibleBranches(jsonHelper.toJson(req.getEligibleBranches()));
        job.setEligibleGradYears(jsonHelper.toJson(req.getEligibleGradYears()));
        job.setApplicationDeadline(req.getApplicationDeadline());
        if (req.getStatus() != null) job.setStatus(req.getStatus());

        job.getRequirements().clear();
        attachRequirements(job, req.getRequirements());
        return jobService.toJobResponse(jobRepository.save(job));
    }

    @Override
    @Transactional
    public JobResponse updateJobStatus(String email, Long jobId, JobStatus status) {
        RecruiterProfile recruiter = getApprovedRecruiter(email);
        Job job = getOwnedJob(recruiter, jobId);
        job.setStatus(status);
        return jobService.toJobResponse(jobRepository.save(job));
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> getMyJobs(String email) {
        RecruiterProfile recruiter = getRecruiter(email);
        return jobRepository.findByRecruiterIdOrderByCreatedAtDesc(recruiter.getId())
                .stream().map(jobService::toJobResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidateApplicationResponse> getJobCandidates(
            String email, Long jobId, String skill, BigDecimal minScore, ApplicationStatus status) {
        RecruiterProfile recruiter = getApprovedRecruiter(email);
        getOwnedJob(recruiter, jobId);

        String skillFilter = skill == null ? null : skill.trim().toLowerCase();

        return applicationRepository.findByJobIdOrderByMatchScoreDesc(jobId).stream()
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> minScore == null || a.getMatchScore().compareTo(minScore) >= 0)
                .map(this::toCandidateResponse)
                .filter(c -> skillFilter == null || skillFilter.isEmpty() || c.getStudentSkills().stream()
                        .anyMatch(s -> s.toLowerCase().contains(skillFilter)))
                .toList();
    }

    @Override
    @Transactional
    public CandidateApplicationResponse updateApplicationStatus(
            String email, Long applicationId, UpdateApplicationStatusRequest request) {
        RecruiterProfile recruiter = getApprovedRecruiter(email);
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!app.getJob().getRecruiter().getId().equals(recruiter.getId())) {
            throw new BadRequestException("You do not have permission to update this application");
        }
        app.setStatus(request.getStatus());
        if (request.getRecruiterNotes() != null) {
            app.setRecruiterNotes(request.getRecruiterNotes());
        }
        Application saved = applicationRepository.save(app);

        notificationService.create(
                app.getStudent().getUser(),
                "Application Status Updated",
                "Your application for " + app.getJob().getTitle() + " at " + recruiter.getCompanyName()
                        + " is now " + request.getStatus().name().replace('_', ' ') + ".",
                NotificationType.APPLICATION_UPDATE,
                saved.getId());

        return toCandidateResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentProfileResponse getStudentProfile(String email, Long studentId) {
        getApprovedRecruiter(email);
        StudentProfile s = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return StudentProfileResponse.builder()
                .id(s.getId())
                .userId(s.getUser().getId())
                .fullName(s.getUser().getFullName())
                .email(s.getUser().getEmail())
                .rollNumber(s.getRollNumber())
                .collegeName(s.getCollegeName())
                .degree(s.getDegree())
                .branch(s.getBranch())
                .graduationYear(s.getGraduationYear())
                .cgpa(s.getCgpa())
                .linkedinUrl(s.getLinkedinUrl())
                .githubUrl(s.getGithubUrl())
                .portfolioUrl(s.getPortfolioUrl())
                .bio(s.getBio())
                .readinessScore(s.getReadinessScore())
                .updatedAt(s.getUpdatedAt())
                .build();
    }

    private void attachRequirements(Job job, List<JobRequirementRequest> reqs) {
        Set<Long> seen = new HashSet<>();
        for (JobRequirementRequest r : reqs) {
            if (!seen.add(r.getSkillId())) {
                continue;
            }
            Skill skill = skillRepository.findById(r.getSkillId())
                    .orElseThrow(() -> new BadRequestException("Skill not found with id: " + r.getSkillId()));
            job.getRequirements().add(JobRequirement.builder()
                    .job(job)
                    .skill(skill)
                    .requirementType(r.getRequirementType() == null ? RequirementType.REQUIRED : r.getRequirementType())
                    .weight(r.getWeight() == null ? BigDecimal.ONE : r.getWeight())
                    .build());
        }
    }

    private RecruiterProfile getRecruiter(String email) {
        return recruiterProfileRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
    }

    private RecruiterProfile getApprovedRecruiter(String email) {
        RecruiterProfile recruiter = getRecruiter(email);
        if (recruiter.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new BadRequestException("Recruiter account is pending administrator approval");
        }
        return recruiter;
    }

    private Job getOwnedJob(RecruiterProfile recruiter, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (!job.getRecruiter().getId().equals(recruiter.getId())) {
            throw new BadRequestException("This job posting does not belong to your company");
        }
        return job;
    }

    private RecruiterProfileResponse toProfileResponse(RecruiterProfile r) {
        return RecruiterProfileResponse.builder()
                .id(r.getId())
                .userId(r.getUser().getId())
                .fullName(r.getUser().getFullName())
                .email(r.getUser().getEmail())
                .companyName(r.getCompanyName())
                .companyWebsite(r.getCompanyWebsite())
                .industry(r.getIndustry())
                .companySize(r.getCompanySize())
                .location(r.getLocation())
                .designation(r.getDesignation())
                .companyDescription(r.getCompanyDescription())
                .approvalStatus(r.getApprovalStatus())
                .approvedAt(r.getApprovedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private CandidateApplicationResponse toCandidateResponse(Application a) {
        List<String> studentSkills = extractedSkillRepository.findByResumeId(a.getResume().getId())
                .stream().map(es -> es.getSkill().getName()).toList();
        return CandidateApplicationResponse.builder()
                .applicationId(a.getId())
                .jobId(a.getJob().getId())
                .jobTitle(a.getJob().getTitle())
                .studentId(a.getStudent().getId())
                .studentName(a.getStudent().getUser().getFullName())
                .studentEmail(a.getStudent().getUser().getEmail())
                .collegeName(a.getStudent().getCollegeName())
                .degree(a.getStudent().getDegree())
                .branch(a.getStudent().getBranch())
                .graduationYear(a.getStudent().getGraduationYear())
                .cgpa(a.getStudent().getCgpa())
                .resumeId(a.getResume().getId())
                .resumeFilename(a.getResume().getOriginalFilename())
                .matchScore(a.getMatchScore())
                .exactMatchScore(a.getExactMatchScore())
                .matchedSkills(jsonHelper.toStringList(a.getMatchedSkillsJson()))
                .missingSkills(jsonHelper.toStringList(a.getMissingSkillsJson()))
                .studentSkills(studentSkills)
                .status(a.getStatus())
                .recruiterNotes(a.getRecruiterNotes())
                .appliedAt(a.getAppliedAt())
                .build();
    }
}
