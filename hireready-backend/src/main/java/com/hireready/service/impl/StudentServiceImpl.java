package com.hireready.service.impl;

import com.hireready.common.JsonHelper;
import com.hireready.common.exception.BadRequestException;
import com.hireready.common.exception.ConflictException;
import com.hireready.common.exception.ResourceNotFoundException;
import com.hireready.dto.student.*;
import com.hireready.entity.*;
import com.hireready.entity.enums.*;
import com.hireready.repository.*;
import com.hireready.service.NotificationService;
import com.hireready.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final ExtractedSkillRepository extractedSkillRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewResultRepository interviewResultRepository;
    private final SkillRecommendationRepository skillRecommendationRepository;
    private final NotificationService notificationService;
    private final com.hireready.ai.JobMatchingEngine matchingEngine;
    private final JsonHelper jsonHelper;

    @Override
    @Transactional(readOnly = true)
    public StudentDashboardResponse getDashboard(String email) {
        StudentProfile student = getStudent(email);
        Optional<Resume> activeResume = resumeRepository
                .findFirstByStudentIdAndIsActiveTrueOrderByUploadedAtDesc(student.getId());

        int skillCount = activeResume
                .map(r -> extractedSkillRepository.findByResumeId(r.getId()).size())
                .orElse(0);

        List<Application> apps = applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId());
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            long count = apps.stream().filter(a -> a.getStatus() == s).count();
            if (count > 0) {
                byStatus.put(s.name(), count);
            }
        }

        return StudentDashboardResponse.builder()
                .profile(toProfileResponse(student))
                .hasActiveResume(activeResume.isPresent())
                .latestResumeQualityScore(activeResume.map(Resume::getQualityScore).orElse(null))
                .extractedSkillCount(skillCount)
                .openJobsCount(jobRepository.countByStatus(JobStatus.OPEN))
                .totalApplications(apps.size())
                .applicationsByStatus(byStatus)
                .interviewAttempts(interviewResultRepository.countByStudentId(student.getId()))
                .pendingRecommendations(skillRecommendationRepository
                        .countByStudentIdAndStatus(student.getId(), RecommendationStatus.PENDING))
                .unreadNotifications(notificationService.getUnreadCount(email))
                .readinessScore(student.getReadinessScore())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(String email) {
        return toProfileResponse(getStudent(email));
    }

    @Override
    @Transactional
    public StudentProfileResponse updateProfile(String email, UpdateStudentProfileRequest req) {
        StudentProfile student = getStudent(email);
        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            User user = student.getUser();
            user.setFullName(req.getFullName().trim());
            userRepository.save(user);
        }
        student.setRollNumber(req.getRollNumber());
        student.setCollegeName(req.getCollegeName().trim());
        student.setDegree(req.getDegree().trim());
        student.setBranch(req.getBranch().trim());
        student.setGraduationYear(req.getGraduationYear());
        student.setCgpa(req.getCgpa());
        student.setPhone(req.getPhone());
        student.setLinkedinUrl(req.getLinkedinUrl());
        student.setGithubUrl(req.getGithubUrl());
        student.setPortfolioUrl(req.getPortfolioUrl());
        student.setBio(req.getBio());
        return toProfileResponse(studentProfileRepository.save(student));
    }

    @Override
    @Transactional
    public ApplicationResponse applyToJob(String email, Long jobId) {
        StudentProfile student = getStudent(email);
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (job.getStatus() != JobStatus.OPEN) {
            throw new BadRequestException("This job posting is no longer accepting applications");
        }
        if (applicationRepository.existsByJobIdAndStudentId(jobId, student.getId())) {
            throw new ConflictException("You have already applied to this job");
        }
        Resume activeResume = resumeRepository
                .findFirstByStudentIdAndIsActiveTrueOrderByUploadedAtDesc(student.getId())
                .orElseThrow(() -> new BadRequestException("Please upload a PDF resume before applying"));

        List<Skill> studentSkills = extractedSkillRepository.findByResumeId(activeResume.getId())
                .stream().map(ExtractedSkill::getSkill).toList();
        var match = matchingEngine.evaluate(student, studentSkills, job);
        BigDecimal weightedPct = match.getWeightedScore();
        BigDecimal exactPct = match.getExactMatchScore();
        List<String> matched = match.getMatchedSkills();
        List<String> missing = match.getMissingSkills();

        Application app = applicationRepository.save(Application.builder()
                .job(job)
                .student(student)
                .resume(activeResume)
                .matchScore(weightedPct)
                .exactMatchScore(exactPct)
                .matchedSkillsJson(jsonHelper.toJson(matched))
                .missingSkillsJson(jsonHelper.toJson(missing))
                .status(ApplicationStatus.APPLIED)
                .build());

        notificationService.create(
                job.getRecruiter().getUser(),
                "New Candidate Application",
                student.getUser().getFullName() + " applied for " + job.getTitle() + " (" + weightedPct + "% match).",
                NotificationType.APPLICATION_UPDATE,
                app.getId());

        return toApplicationResponse(app);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(String email) {
        StudentProfile student = getStudent(email);
        return applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId())
                .stream().map(this::toApplicationResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecommendationResponse> getRecommendations(String email) {
        StudentProfile student = getStudent(email);
        return skillRecommendationRepository.findByStudentIdOrderByPriorityAscCreatedAtDesc(student.getId())
                .stream().map(this::toRecommendationResponse).toList();
    }

    @Override
    @Transactional
    public RecommendationResponse updateRecommendationStatus(String email, Long recommendationId, RecommendationStatus status) {
        StudentProfile student = getStudent(email);
        SkillRecommendation rec = skillRecommendationRepository.findById(recommendationId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill recommendation not found"));
        if (!rec.getStudent().getId().equals(student.getId())) {
            throw new BadRequestException("Recommendation does not belong to the authenticated student");
        }
        rec.setStatus(status);
        return toRecommendationResponse(skillRecommendationRepository.save(rec));
    }

    private StudentProfile getStudent(String email) {
        return studentProfileRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
    }

    private StudentProfileResponse toProfileResponse(StudentProfile s) {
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
                .phone(s.getPhone())
                .linkedinUrl(s.getLinkedinUrl())
                .githubUrl(s.getGithubUrl())
                .portfolioUrl(s.getPortfolioUrl())
                .bio(s.getBio())
                .readinessScore(s.getReadinessScore())
                .updatedAt(s.getUpdatedAt())
                .build();
    }

    private ApplicationResponse toApplicationResponse(Application a) {
        return ApplicationResponse.builder()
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
                .build();
    }

    private RecommendationResponse toRecommendationResponse(SkillRecommendation r) {
        return RecommendationResponse.builder()
                .id(r.getId())
                .skillId(r.getSkill().getId())
                .skillName(r.getSkill().getName())
                .sourceJobId(r.getSourceJob() == null ? null : r.getSourceJob().getId())
                .sourceJobTitle(r.getSourceJob() == null ? null : r.getSourceJob().getTitle())
                .priority(r.getPriority())
                .reason(r.getReason())
                .learningPlan(r.getLearningPlan())
                .resourceLinks(jsonHelper.toObject(r.getResourceLinksJson()))
                .status(r.getStatus())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
