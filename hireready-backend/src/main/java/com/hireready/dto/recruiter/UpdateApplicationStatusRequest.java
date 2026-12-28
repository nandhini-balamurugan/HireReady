package com.hireready.dto.recruiter;

import com.hireready.entity.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateApplicationStatusRequest {
    @NotNull(message = "Application status is required")
    private ApplicationStatus status;

    @Size(max = 1000)
    private String recruiterNotes;
}
