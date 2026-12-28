package com.hireready.service;

import com.hireready.dto.job.CreateJobRequest;
import com.hireready.dto.job.JobResponse;
import com.hireready.dto.recruiter.*;
import com.hireready.dto.student.StudentProfileResponse;
import com.hireready.entity.enums.ApplicationStatus;
import com.hireready.entity.enums.JobStatus;

import java.math.BigDecimal;
import java.util.List;

public interface RecruiterService {
    RecruiterDashboardResponse getDashboard(String email);
    RecruiterProfileResponse getProfile(String email);
    RecruiterProfileResponse updateProfile(String email, UpdateRecruiterProfileRequest request);
    JobResponse createJob(String email, CreateJobRequest request);
    JobResponse updateJob(String email, Long jobId, CreateJobRequest request);
    JobResponse updateJobStatus(String email, Long jobId, JobStatus status);
    List<JobResponse> getMyJobs(String email);
    List<CandidateApplicationResponse> getJobCandidates(
            String email, Long jobId, String skill, BigDecimal minScore, ApplicationStatus status);
    CandidateApplicationResponse updateApplicationStatus(
            String email, Long applicationId, UpdateApplicationStatusRequest request);
    StudentProfileResponse getStudentProfile(String email, Long studentId);
}
