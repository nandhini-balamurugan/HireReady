package com.hireready.dto.student;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStudentProfileRequest {

    @Size(max = 120)
    private String fullName;

    @Size(max = 50)
    private String rollNumber;

    @NotBlank(message = "College name is required")
    @Size(max = 150)
    private String collegeName;

    @NotBlank(message = "Degree is required")
    @Size(max = 80)
    private String degree;

    @NotBlank(message = "Branch is required")
    @Size(max = 80)
    private String branch;

    @NotNull(message = "Graduation year is required")
    @Min(2020)
    @Max(2035)
    private Integer graduationYear;

    @DecimalMin("0.0")
    @DecimalMax("10.0")
    private BigDecimal cgpa;

    @Size(max = 20)
    private String phone;

    @Size(max = 255)
    private String linkedinUrl;

    @Size(max = 255)
    private String githubUrl;

    @Size(max = 255)
    private String portfolioUrl;

    @Size(max = 2000)
    private String bio;
}
