package com.hireready.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {
    private long totalStudents;
    private long totalRecruiters;
    private long pendingRecruiters;
    private long approvedRecruiters;
    private long totalJobs;
    private long openJobs;
    private long totalApplications;
    private long shortlistedCount;
    private long selectedCount;
    private Map<String, Long> applicationsByStatus;
    private Map<String, Long> studentsByBranch;
}
