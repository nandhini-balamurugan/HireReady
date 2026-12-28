package com.hireready.controller;

import com.hireready.common.ApiResponse;
import com.hireready.dto.admin.UpdateJobStatusRequest;
import com.hireready.dto.job.CreateJobRequest;
import com.hireready.dto.job.JobResponse;
import com.hireready.dto.recruiter.*;
import com.hireready.dto.student.StudentProfileResponse;
import com.hireready.entity.enums.ApplicationStatus;
import com.hireready.service.RecruiterService;
import com.hireready.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/recruiter")
@RequiredArgsConstructor
@Tag(name = "Recruiter Portal", description = "Company profile, job postings, candidate screening, and resume access")
public class RecruiterController {

    private final RecruiterService recruiterService;
    private final ResumeService resumeService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get recruiter dashboard summary")
    public ApiResponse<RecruiterDashboardResponse> dashboard(Authentication auth) {
        return ApiResponse.ok(recruiterService.getDashboard(auth.getName()));
    }

    @GetMapping("/profile")
    @Operation(summary = "Get recruiter company profile")
    public ApiResponse<RecruiterProfileResponse> getProfile(Authentication auth) {
        return ApiResponse.ok(recruiterService.getProfile(auth.getName()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update recruiter company profile")
    public ApiResponse<RecruiterProfileResponse> updateProfile(
            Authentication auth, @Valid @RequestBody UpdateRecruiterProfileRequest request) {
        return ApiResponse.ok("Company profile updated successfully",
                recruiterService.updateProfile(auth.getName(), request));
    }

    @PostMapping("/jobs")
    @Operation(summary = "Post a new job opportunity (requires approved recruiter)")
    public ResponseEntity<ApiResponse<JobResponse>> createJob(
            Authentication auth, @Valid @RequestBody CreateJobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Job posted successfully",
                        recruiterService.createJob(auth.getName(), request)));
    }

    @PutMapping("/jobs/{jobId}")
    @Operation(summary = "Update an existing job posting")
    public ApiResponse<JobResponse> updateJob(
            Authentication auth, @PathVariable Long jobId, @Valid @RequestBody CreateJobRequest request) {
        return ApiResponse.ok("Job updated successfully",
                recruiterService.updateJob(auth.getName(), jobId, request));
    }

    @PatchMapping("/jobs/{jobId}/status")
    @Operation(summary = "Update job posting status (OPEN, CLOSED, DRAFT)")
    public ApiResponse<JobResponse> updateJobStatus(
            Authentication auth, @PathVariable Long jobId, @Valid @RequestBody UpdateJobStatusRequest request) {
        return ApiResponse.ok("Job status updated",
                recruiterService.updateJobStatus(auth.getName(), jobId, request.getStatus()));
    }

    @GetMapping("/jobs")
    @Operation(summary = "List jobs posted by this recruiter")
    public ApiResponse<List<JobResponse>> listMyJobs(Authentication auth) {
        return ApiResponse.ok(recruiterService.getMyJobs(auth.getName()));
    }

    @GetMapping("/jobs/{jobId}/candidates")
    @Operation(summary = "View and filter candidates ranked by compatibility score")
    public ApiResponse<List<CandidateApplicationResponse>> listCandidates(
            Authentication auth,
            @PathVariable Long jobId,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) BigDecimal minScore,
            @RequestParam(required = false) ApplicationStatus status) {
        return ApiResponse.ok(recruiterService.getJobCandidates(auth.getName(), jobId, skill, minScore, status));
    }

    @PatchMapping("/applications/{applicationId}/status")
    @Operation(summary = "Shortlist, schedule interview, select, or reject a candidate")
    public ApiResponse<CandidateApplicationResponse> updateApplicationStatus(
            Authentication auth,
            @PathVariable Long applicationId,
            @Valid @RequestBody UpdateApplicationStatusRequest request) {
        return ApiResponse.ok("Application status updated",
                recruiterService.updateApplicationStatus(auth.getName(), applicationId, request));
    }

    @GetMapping("/students/{studentId}/profile")
    @Operation(summary = "View a student's academic and career profile")
    public ApiResponse<StudentProfileResponse> getStudentProfile(
            Authentication auth, @PathVariable Long studentId) {
        return ApiResponse.ok(recruiterService.getStudentProfile(auth.getName(), studentId));
    }

    @GetMapping("/resumes/{resumeId}/download")
    @Operation(summary = "Download an applicant's PDF resume")
    public ResponseEntity<Resource> downloadCandidateResume(
            Authentication auth, @PathVariable Long resumeId) {
        Resource resource = resumeService.downloadResumeForRecruiter(auth.getName(), resumeId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"candidate-resume-" + resumeId + ".pdf\"")
                .body(resource);
    }
}
