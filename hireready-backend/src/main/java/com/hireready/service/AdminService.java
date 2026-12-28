package com.hireready.service;

import com.hireready.dto.admin.*;
import com.hireready.dto.job.JobResponse;
import com.hireready.dto.student.ApplicationResponse;
import com.hireready.entity.enums.ApprovalStatus;
import com.hireready.entity.enums.JobStatus;

import java.util.List;
import java.util.Map;

public interface AdminService {
    AdminDashboardResponse getDashboard();
    List<AdminStudentResponse> getAllStudents();
    List<AdminRecruiterResponse> getAllRecruiters(ApprovalStatus status);
    AdminRecruiterResponse updateRecruiterApproval(String adminEmail, Long recruiterId, ApprovalStatus status);
    void updateUserStatus(Long userId, boolean isActive);
    List<JobResponse> getAllJobs();
    JobResponse updateJobStatus(Long jobId, JobStatus status);
    List<ApplicationResponse> getAllApplications();
    Map<String, Object> getPlacementSummaryReport();
}
