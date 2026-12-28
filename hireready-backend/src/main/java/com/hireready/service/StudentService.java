package com.hireready.service;

import com.hireready.dto.student.*;
import com.hireready.entity.enums.RecommendationStatus;

import java.util.List;

public interface StudentService {
    StudentDashboardResponse getDashboard(String email);
    StudentProfileResponse getProfile(String email);
    StudentProfileResponse updateProfile(String email, UpdateStudentProfileRequest request);
    ApplicationResponse applyToJob(String email, Long jobId);
    List<ApplicationResponse> getMyApplications(String email);
    List<RecommendationResponse> getRecommendations(String email);
    RecommendationResponse updateRecommendationStatus(String email, Long recommendationId, RecommendationStatus status);
}
