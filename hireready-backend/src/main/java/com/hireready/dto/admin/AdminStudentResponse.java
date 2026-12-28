package com.hireready.dto.admin;

import com.hireready.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminStudentResponse {
    private Long studentId;
    private Long userId;
    private String fullName;
    private String email;
    private Boolean isActive;
    private Role role;
    private String collegeName;
    private String degree;
    private String branch;
    private Integer graduationYear;
    private BigDecimal cgpa;
    private BigDecimal readinessScore;
    private long applicationsCount;
    private LocalDateTime createdAt;
}
