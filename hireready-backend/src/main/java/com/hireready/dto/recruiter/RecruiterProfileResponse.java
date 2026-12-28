package com.hireready.dto.recruiter;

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
public class RecruiterProfileResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String companyName;
    private String companyWebsite;
    private String industry;
    private String companySize;
    private String location;
    private String designation;
    private String companyDescription;
    private ApprovalStatus approvalStatus;
    private LocalDateTime approvedAt;
    private LocalDateTime updatedAt;
}
