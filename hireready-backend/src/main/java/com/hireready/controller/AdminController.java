package com.hireready.controller;

import com.hireready.common.ApiResponse;
import com.hireready.dto.admin.*;
import com.hireready.dto.job.JobResponse;
import com.hireready.dto.student.ApplicationResponse;
import com.hireready.entity.enums.ApprovalStatus;
import com.hireready.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Administrator Portal", description = "Account management, recruiter approvals, job moderation, and placement reports")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get platform-wide placement statistics")
    public ApiResponse<AdminDashboardResponse> dashboard() {
        return ApiResponse.ok(adminService.getDashboard());
    }

    @GetMapping("/students")
    @Operation(summary = "List all registered students")
    public ApiResponse<List<AdminStudentResponse>> listStudents() {
        return ApiResponse.ok(adminService.getAllStudents());
    }

    @GetMapping("/recruiters")
    @Operation(summary = "List recruiters (optionally filtered by approval status)")
    public ApiResponse<List<AdminRecruiterResponse>> listRecruiters(
            @RequestParam(required = false) ApprovalStatus status) {
        return ApiResponse.ok(adminService.getAllRecruiters(status));
    }

    @PatchMapping("/recruiters/{recruiterId}/approval")
    @Operation(summary = "Approve or reject a recruiter registration")
    public ApiResponse<AdminRecruiterResponse> updateRecruiterApproval(
            Authentication auth,
            @PathVariable Long recruiterId,
            @Valid @RequestBody UpdateRecruiterApprovalRequest request) {
        return ApiResponse.ok("Recruiter approval status updated",
                adminService.updateRecruiterApproval(auth.getName(), recruiterId, request.getApprovalStatus()));
    }

    @PatchMapping("/users/{userId}/status")
    @Operation(summary = "Activate or deactivate a user account")
    public ApiResponse<Void> updateUserStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserStatusRequest request) {
        adminService.updateUserStatus(userId, request.getIsActive());
        return ApiResponse.ok("User account status updated", null);
    }

    @GetMapping("/jobs")
    @Operation(summary = "List all job postings across all recruiters")
    public ApiResponse<List<JobResponse>> listJobs() {
        return ApiResponse.ok(adminService.getAllJobs());
    }

    @PatchMapping("/jobs/{jobId}/status")
    @Operation(summary = "Moderate job posting status")
    public ApiResponse<JobResponse> updateJobStatus(
            @PathVariable Long jobId,
            @Valid @RequestBody UpdateJobStatusRequest request) {
        return ApiResponse.ok("Job status updated",
                adminService.updateJobStatus(jobId, request.getStatus()));
    }

    @GetMapping("/applications")
    @Operation(summary = "Monitor all student applications")
    public ApiResponse<List<ApplicationResponse>> listApplications() {
        return ApiResponse.ok(adminService.getAllApplications());
    }

    @GetMapping("/reports/summary")
    @Operation(summary = "Generate placement summary report")
    public ApiResponse<Map<String, Object>> placementSummaryReport() {
        return ApiResponse.ok(adminService.getPlacementSummaryReport());
    }
}
