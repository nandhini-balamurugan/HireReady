package com.hireready.dto.recruiter;

import com.hireready.entity.enums.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateApplicationResponse {
    private Long applicationId;
    private Long jobId;
    private String jobTitle;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String collegeName;
    private String degree;
    private String branch;
    private Integer graduationYear;
    private BigDecimal cgpa;
    private Long resumeId;
    private String resumeFilename;
    private BigDecimal matchScore;
    private BigDecimal exactMatchScore;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> studentSkills;
    private ApplicationStatus status;
    private String recruiterNotes;
    private LocalDateTime appliedAt;
}
