package com.hireready.dto.recruiter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRecruiterProfileRequest {

    @Size(max = 120)
    private String fullName;

    @NotBlank(message = "Company name is required")
    @Size(max = 150)
    private String companyName;

    @Size(max = 255)
    private String companyWebsite;

    @Size(max = 100)
    private String industry;

    @Size(max = 50)
    private String companySize;

    @Size(max = 120)
    private String location;

    @Size(max = 100)
    private String designation;

    @Size(max = 2000)
    private String companyDescription;
}
