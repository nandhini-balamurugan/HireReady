package com.hireready.dto.recruiter;

import com.hireready.entity.enums.ApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterDashboardResponse {
    private RecruiterProfileResponse profile;
    private ApprovalStatus approvalStatus;
    private long totalJobs;
    private long openJobs;
    private long totalApplicants;
    private Map<String, Long> applicantsByStatus;
    private long unreadNotifications;
}
