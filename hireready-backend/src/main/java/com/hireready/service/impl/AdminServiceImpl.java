package com.hireready.service.impl;

import com.hireready.common.JsonHelper;
import com.hireready.common.exception.ResourceNotFoundException;
import com.hireready.dto.admin.*;
import com.hireready.dto.job.JobResponse;
import com.hireready.dto.student.ApplicationResponse;
import com.hireready.entity.*;
import com.hireready.entity.enums.*;
import com.hireready.repository.*;
import com.hireready.service.AdminService;
import com.hireready.service.JobService;
import com.hireready.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final JobService jobService;
    private final NotificationService notificationService;
    private final JsonHelper jsonHelper;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        List<StudentProfile> students = studentProfileRepository.findAll();
        List<Application> apps = applicationRepository.findAll();

        Map<String, Long> appsByStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            long count = apps.stream().filter(a -> a.getStatus() == s).count();
            appsByStatus.put(s.name(), count);
        }

        Map<String, Long> studentsByBranch = students.stream()
                .collect(Collectors.groupingBy(StudentProfile::getBranch, LinkedHashMap::new, Collectors.counting()));

        return AdminDashboardResponse.builder()
                .totalStudents(students.size())
                .totalRecruiters(recruiterProfileRepository.count())
                .pendingRecruiters(recruiterProfileRepository.countByApprovalStatus(ApprovalStatus.PENDING))
                .approvedRecruiters(recruiterProfileRepository.countByApprovalStatus(ApprovalStatus.APPROVED))
                .totalJobs(jobRepository.count())
                .openJobs(jobRepository.countByStatus(JobStatus.OPEN))
                .totalApplications(apps.size())
                .shortlistedCount(applicationRepository.countByStatus(ApplicationStatus.SHORTLISTED))
                .selectedCount(applicationRepository.countByStatus(ApplicationStatus.SELECTED))
                .applicationsByStatus(appsByStatus)
                .studentsByBranch(studentsByBranch)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminStudentResponse> getAllStudents() {
        return studentProfileRepository.findAll().stream()
                .map(s -> AdminStudentResponse.builder()
                        .studentId(s.getId())
                        .userId(s.getUser().getId())
                        .fullName(s.getUser().getFullName())
                        .email(s.getUser().getEmail())
                        .isActive(s.getUser().getIsActive())
                        .role(s.getUser().getRole())
                        .collegeName(s.getCollegeName())
                        .degree(s.getDegree())
                        .branch(s.getBranch())
                        .graduationYear(s.getGraduationYear())
                        .cgpa(s.getCgpa())
                        .readinessScore(s.getReadinessScore())
                        .applicationsCount(applicationRepository.countByStudentId(s.getId()))
                        .createdAt(s.getUser().getCreatedAt())
                        .build())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminRecruiterResponse> getAllRecruiters(ApprovalStatus status) {
        List<RecruiterProfile> list = status == null
                ? recruiterProfileRepository.findAll()
                : recruiterProfileRepository.findByApprovalStatus(status);
        return list.stream().map(this::toRecruiterResponse).toList();
    }

    @Override
    @Transactional
    public AdminRecruiterResponse updateRecruiterApproval(String adminEmail, Long recruiterId, ApprovalStatus status) {
        User admin = userRepository.findByEmailIgnoreCase(adminEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));
        RecruiterProfile rp = recruiterProfileRepository.findById(recruiterId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));

        rp.setApprovalStatus(status);
        rp.setApprovedBy(admin);
        rp.setApprovedAt(LocalDateTime.now());
        RecruiterProfile saved = recruiterProfileRepository.save(rp);

        notificationService.create(
                rp.getUser(),
                "Recruiter Account " + status.name(),
                "Your recruiter registration for " + rp.getCompanyName() + " has been marked " + status.name() + ".",
                NotificationType.RECRUITER_APPROVAL,
                saved.getId());

        return toRecruiterResponse(saved);
    }

    @Override
    @Transactional
    public void updateUserStatus(Long userId, boolean isActive) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setIsActive(isActive);
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll().stream().map(jobService::toJobResponse).toList();
    }

    @Override
    @Transactional
    public JobResponse updateJobStatus(Long jobId, JobStatus status) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        job.setStatus(status);
        return jobService.toJobResponse(jobRepository.save(job));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getAllApplications() {
        return applicationRepository.findAll().stream()
                .map(a -> ApplicationResponse.builder()
                        .id(a.getId())
                        .jobId(a.getJob().getId())
                        .jobTitle(a.getJob().getTitle())
                        .companyName(a.getJob().getRecruiter().getCompanyName())
                        .jobLocation(a.getJob().getLocation())
                        .resumeId(a.getResume().getId())
                        .matchScore(a.getMatchScore())
                        .exactMatchScore(a.getExactMatchScore())
                        .matchedSkills(jsonHelper.toStringList(a.getMatchedSkillsJson()))
                        .missingSkills(jsonHelper.toStringList(a.getMissingSkillsJson()))
                        .status(a.getStatus())
                        .recruiterNotes(a.getRecruiterNotes())
                        .appliedAt(a.getAppliedAt())
                        .updatedAt(a.getUpdatedAt())
                        .build())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPlacementSummaryReport() {
        AdminDashboardResponse stats = getDashboard();
        long uniquePlacedStudents = applicationRepository.findAll().stream()
                .filter(a -> a.getStatus() == ApplicationStatus.SELECTED)
                .map(a -> a.getStudent().getId())
                .distinct()
                .count();
        double placementRate = stats.getTotalStudents() == 0
                ? 0.0
                : Math.round((uniquePlacedStudents * 10000.0) / stats.getTotalStudents()) / 100.0;

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("generatedAt", Instant.now().toString());
        report.put("metrics", stats);
        report.put("uniqueStudentsPlaced", uniquePlacedStudents);
        report.put("placementRatePercent", placementRate);
        return report;
    }

    private AdminRecruiterResponse toRecruiterResponse(RecruiterProfile r) {
        return AdminRecruiterResponse.builder()
                .recruiterId(r.getId())
                .userId(r.getUser().getId())
                .fullName(r.getUser().getFullName())
                .email(r.getUser().getEmail())
                .isActive(r.getUser().getIsActive())
                .companyName(r.getCompanyName())
                .companyWebsite(r.getCompanyWebsite())
                .industry(r.getIndustry())
                .location(r.getLocation())
                .designation(r.getDesignation())
                .approvalStatus(r.getApprovalStatus())
                .jobsPosted(jobRepository.findByRecruiterIdOrderByCreatedAtDesc(r.getId()).size())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
