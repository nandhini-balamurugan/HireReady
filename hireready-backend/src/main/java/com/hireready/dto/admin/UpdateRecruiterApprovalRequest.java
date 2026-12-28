package com.hireready.dto.admin;

import com.hireready.entity.enums.ApprovalStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRecruiterApprovalRequest {
    @NotNull(message = "Approval status is required")
    private ApprovalStatus approvalStatus;
}
