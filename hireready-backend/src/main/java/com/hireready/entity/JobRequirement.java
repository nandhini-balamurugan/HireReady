package com.hireready.entity;

import com.hireready.entity.enums.RequirementType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "job_requirements",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_job_skill", columnNames = {"job_id", "skill_id"})
        },
        indexes = {
                @Index(name = "idx_job_req_skill", columnList = "skill_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_job_req_job"))
    private Job job;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "skill_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_job_req_skill"))
    private Skill skill;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "requirement_type", nullable = false, length = 20)
    private RequirementType requirementType = RequirementType.REQUIRED;

    @Builder.Default
    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal weight = BigDecimal.ONE;
}
