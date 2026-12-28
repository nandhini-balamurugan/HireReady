package com.hireready.service;

import com.hireready.dto.resume.ResumeResponse;
import com.hireready.entity.Resume;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ResumeService {
    ResumeResponse uploadStudentResume(String studentEmail, MultipartFile file);
    List<ResumeResponse> getStudentResumes(String studentEmail);
    ResumeResponse getStudentResumeById(String studentEmail, Long resumeId);
    Resource downloadStudentResume(String studentEmail, Long resumeId);
    Resource downloadResumeForRecruiter(String recruiterEmail, Long resumeId);
    ResumeResponse toResponse(Resume resume);
}
