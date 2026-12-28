package com.hireready.service.impl;

import com.hireready.ai.PdfTextExtractor;
import com.hireready.ai.SkillExtractionService;
import com.hireready.common.JsonHelper;
import com.hireready.common.exception.BadRequestException;
import com.hireready.common.exception.ResourceNotFoundException;
import com.hireready.dto.resume.ExtractedSkillResponse;
import com.hireready.dto.resume.ResumeResponse;
import com.hireready.entity.ExtractedSkill;
import com.hireready.entity.RecruiterProfile;
import com.hireready.entity.Resume;
import com.hireready.entity.StudentProfile;
import com.hireready.entity.enums.ApprovalStatus;
import com.hireready.entity.enums.NotificationType;
import com.hireready.repository.ApplicationRepository;
import com.hireready.repository.ExtractedSkillRepository;
import com.hireready.repository.RecruiterProfileRepository;
import com.hireready.repository.ResumeRepository;
import com.hireready.repository.StudentProfileRepository;
import com.hireready.service.FileStorageService;
import com.hireready.service.NotificationService;
import com.hireready.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private final ResumeRepository resumeRepository;
    private final ExtractedSkillRepository extractedSkillRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final ApplicationRepository applicationRepository;
    private final FileStorageService fileStorageService;
    private final PdfTextExtractor pdfTextExtractor;
    private final SkillExtractionService skillExtractionService;
    private final NotificationService notificationService;
    private final JsonHelper jsonHelper;

    @Override
    @Transactional
    public ResumeResponse uploadStudentResume(String studentEmail, MultipartFile file) {
        StudentProfile student = studentProfileRepository.findByUserEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        FileStorageService.StoredFile stored = fileStorageService.storeResumePdf(file);

        // Extract text and run NLP skill + quality analysis immediately
        String rawText = pdfTextExtractor.extractText(stored.storagePath());
        SkillExtractionService.ResumeAnalysisResult analysis = skillExtractionService.analyze(rawText);

        // Deactivate previous resumes so only the latest upload is active by default
        List<Resume> existing = resumeRepository.findByStudentIdOrderByUploadedAtDesc(student.getId());
        existing.forEach(r -> r.setIsActive(false));
        resumeRepository.saveAll(existing);

        Resume resume = resumeRepository.save(Resume.builder()
                .student(student)
                .originalFilename(stored.originalFilename())
                .storedFilename(stored.storedFilename())
                .storagePath(stored.storagePath())
                .fileSizeBytes(stored.sizeBytes())
                .rawText(rawText)
                .educationJson(jsonHelper.toJson(analysis.getEducation()))
                .projectsJson(jsonHelper.toJson(analysis.getProjects()))
                .experienceJson(jsonHelper.toJson(analysis.getExperience()))
                .certificationsJson(jsonHelper.toJson(analysis.getCertifications()))
                .qualityScore(analysis.getQualityScore())
                .qualityReportJson(jsonHelper.toJson(analysis.getQualityReport()))
                .analysisSource(analysis.getSource())
                .isActive(true)
                .build());

        for (SkillExtractionService.DetectedSkill d : analysis.getSkills()) {
            extractedSkillRepository.save(ExtractedSkill.builder()
                    .resume(resume)
                    .skill(d.getSkill())
                    .proficiencyHint(d.getProficiencyHint())
                    .confidenceScore(d.getConfidence())
                    .isManualOverride(false)
                    .build());
        }

        // Update student's overall placement readiness score based on resume quality
        student.setReadinessScore(BigDecimal.valueOf(analysis.getQualityScore()));
        studentProfileRepository.save(student);

        notificationService.create(
                student.getUser(),
                "Resume Analyzed (" + analysis.getQualityScore() + "/100)",
                "Extracted " + analysis.getSkills().size() + " technical skills from \""
                        + stored.originalFilename() + "\".",
                NotificationType.RESUME_ANALYZED,
                resume.getId());

        return toResponse(resume);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumeResponse> getStudentResumes(String studentEmail) {
        StudentProfile student = studentProfileRepository.findByUserEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return resumeRepository.findByStudentIdOrderByUploadedAtDesc(student.getId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeResponse getStudentResumeById(String studentEmail, Long resumeId) {
        StudentProfile student = studentProfileRepository.findByUserEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        if (!resume.getStudent().getId().equals(student.getId())) {
            throw new BadRequestException("Resume does not belong to the authenticated student");
        }
        return toResponse(resume);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource downloadStudentResume(String studentEmail, Long resumeId) {
        StudentProfile student = studentProfileRepository.findByUserEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        if (!resume.getStudent().getId().equals(student.getId())) {
            throw new BadRequestException("Resume does not belong to the authenticated student");
        }
        return fileStorageService.loadFileAsResource(resume.getStoragePath());
    }

    @Override
    @Transactional(readOnly = true)
    public Resource downloadResumeForRecruiter(String recruiterEmail, Long resumeId) {
        RecruiterProfile recruiter = recruiterProfileRepository.findByUserEmailIgnoreCase(recruiterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
        if (recruiter.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new BadRequestException("Your recruiter account must be approved before accessing student resumes");
        }
        resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        boolean hasApplicant = applicationRepository.findByJobRecruiterIdOrderByAppliedAtDesc(recruiter.getId())
                .stream().anyMatch(app -> app.getResume().getId().equals(resumeId));
        if (!hasApplicant) {
            throw new BadRequestException("You can only download resumes of candidates who applied to your jobs");
        }
        Resume resume = resumeRepository.findById(resumeId).orElseThrow();
        return fileStorageService.loadFileAsResource(resume.getStoragePath());
    }

    @Override
    public ResumeResponse toResponse(Resume resume) {
        List<ExtractedSkillResponse> skills = extractedSkillRepository.findByResumeId(resume.getId()).stream()
                .map(es -> ExtractedSkillResponse.builder()
                        .id(es.getId())
                        .skillId(es.getSkill().getId())
                        .skillName(es.getSkill().getName())
                        .canonicalKey(es.getSkill().getCanonicalKey())
                        .category(es.getSkill().getCategory())
                        .skillFamily(es.getSkill().getSkillFamily())
                        .proficiencyHint(es.getProficiencyHint())
                        .confidenceScore(es.getConfidenceScore())
                        .isManualOverride(es.getIsManualOverride())
                        .build())
                .toList();

        return ResumeResponse.builder()
                .id(resume.getId())
                .studentId(resume.getStudent().getId())
                .originalFilename(resume.getOriginalFilename())
                .fileSizeBytes(resume.getFileSizeBytes())
                .education(jsonHelper.toObject(resume.getEducationJson()))
                .projects(jsonHelper.toObject(resume.getProjectsJson()))
                .experience(jsonHelper.toObject(resume.getExperienceJson()))
                .certifications(jsonHelper.toObject(resume.getCertificationsJson()))
                .qualityScore(resume.getQualityScore())
                .qualityReport(jsonHelper.toObject(resume.getQualityReportJson()))
                .analysisSource(resume.getAnalysisSource())
                .isActive(resume.getIsActive())
                .skills(skills)
                .uploadedAt(resume.getUploadedAt())
                .build();
    }
}
