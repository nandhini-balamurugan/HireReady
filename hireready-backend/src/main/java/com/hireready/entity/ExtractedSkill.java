package com.hireready.entity;

import com.hireready.entity.enums.ProficiencyHint;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "extracted_skills",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_resume_skill", columnNames = {"resume_id", "skill_id"})
        },
        indexes = {
                @Index(name = "idx_ext_skill_skill", columnList = "skill_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExtractedSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ext_skill_resume"))
    private Resume resume;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "skill_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ext_skill_master"))
    private Skill skill;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "proficiency_hint", nullable = false, length = 20)
    private ProficiencyHint proficiencyHint = ProficiencyHint.UNKNOWN;

    @Builder.Default
    @Column(name = "confidence_score", nullable = false, precision = 4, scale = 3)
    private BigDecimal confidenceScore = BigDecimal.ONE;

    @Builder.Default
    @Column(name = "is_manual_override", nullable = false)
    private Boolean isManualOverride = false;
}
