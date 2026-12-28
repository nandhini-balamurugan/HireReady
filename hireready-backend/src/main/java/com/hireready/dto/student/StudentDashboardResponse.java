package com.hireready.dto.student;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDashboardResponse {
    private StudentProfileResponse profile;
    private boolean hasActiveResume;
    private Integer latestResumeQualityScore;
    private int extractedSkillCount;
    private long openJobsCount;
    private long totalApplications;
    private Map<String, Long> applicationsByStatus;
    private long interviewAttempts;
    private long pendingRecommendations;
    private long unreadNotifications;
    private BigDecimal readinessScore;
}
