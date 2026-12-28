package com.hireready.dto.admin;

import com.hireready.entity.enums.ApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminRecruiterResponse {
    private Long recruiterId;
    private Long userId;
    private String fullName;
    private String email;
    private Boolean isActive;
    private String companyName;
    private String companyWebsite;
    private String industry;
    private String location;
    private String designation;
    private ApprovalStatus approvalStatus;
    private long jobsPosted;
    private LocalDateTime createdAt;
}
