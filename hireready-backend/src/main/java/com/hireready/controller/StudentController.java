package com.hireready.controller;

import com.hireready.common.ApiResponse;
import com.hireready.dto.resume.ResumeResponse;
import com.hireready.dto.student.*;
import com.hireready.service.ResumeService;
import com.hireready.service.StudentService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/student")
@RequiredArgsConstructor
@Tag(name = "Student Portal", description = "Student profile, PDF resume management, job applications, and recommendations")
public class StudentController {

    private final StudentService studentService;
    private final ResumeService resumeService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get student dashboard summary")
    public ApiResponse<StudentDashboardResponse> dashboard(Authentication auth) {
        return ApiResponse.ok(studentService.getDashboard(auth.getName()));
    }

    @GetMapping("/profile")
    @Operation(summary = "Get student profile")
    public ApiResponse<StudentProfileResponse> getProfile(Authentication auth) {
        return ApiResponse.ok(studentService.getProfile(auth.getName()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update student profile")
    public ApiResponse<StudentProfileResponse> updateProfile(
            Authentication auth, @Valid @RequestBody UpdateStudentProfileRequest request) {
        return ApiResponse.ok("Profile updated successfully",
                studentService.updateProfile(auth.getName(), request));
    }

    @PostMapping(value = "/resumes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a PDF resume")
    public ResponseEntity<ApiResponse<ResumeResponse>> uploadResume(
            Authentication auth, @RequestPart("file") MultipartFile file) {
        ResumeResponse uploaded = resumeService.uploadStudentResume(auth.getName(), file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Resume uploaded successfully", uploaded));
    }

    @GetMapping("/resumes")
    @Operation(summary = "List uploaded resumes")
    public ApiResponse<List<ResumeResponse>> listResumes(Authentication auth) {
        return ApiResponse.ok(resumeService.getStudentResumes(auth.getName()));
    }

    @GetMapping("/resumes/{resumeId}")
    @Operation(summary = "Get details of an uploaded resume")
    public ApiResponse<ResumeResponse> getResume(Authentication auth, @PathVariable Long resumeId) {
        return ApiResponse.ok(resumeService.getStudentResumeById(auth.getName(), resumeId));
    }

    @GetMapping("/resumes/{resumeId}/download")
    @Operation(summary = "Download an uploaded resume PDF")
    public ResponseEntity<Resource> downloadResume(Authentication auth, @PathVariable Long resumeId) {
        ResumeResponse meta = resumeService.getStudentResumeById(auth.getName(), resumeId);
        Resource resource = resumeService.downloadStudentResume(auth.getName(), resumeId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + meta.getOriginalFilename() + "\"")
                .body(resource);
    }

    @PostMapping("/jobs/{jobId}/apply")
    @Operation(summary = "Apply to an open job using the active resume")
    public ResponseEntity<ApiResponse<ApplicationResponse>> applyToJob(
            Authentication auth, @PathVariable Long jobId) {
        ApplicationResponse app = studentService.applyToJob(auth.getName(), jobId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application submitted successfully", app));
    }

    @GetMapping("/applications")
    @Operation(summary = "Track student job applications")
    public ApiResponse<List<ApplicationResponse>> listApplications(Authentication auth) {
        return ApiResponse.ok(studentService.getMyApplications(auth.getName()));
    }

    @GetMapping("/recommendations")
    @Operation(summary = "Get personalized skill recommendations")
    public ApiResponse<List<RecommendationResponse>> listRecommendations(Authentication auth) {
        return ApiResponse.ok(studentService.getRecommendations(auth.getName()));
    }

    @PatchMapping("/recommendations/{recommendationId}/status")
    @Operation(summary = "Update learning progress for a skill recommendation")
    public ApiResponse<RecommendationResponse> updateRecommendationStatus(
            Authentication auth,
            @PathVariable Long recommendationId,
            @Valid @RequestBody UpdateRecommendationStatusRequest request) {
        return ApiResponse.ok("Recommendation status updated",
                studentService.updateRecommendationStatus(auth.getName(), recommendationId, request.getStatus()));
    }
}
