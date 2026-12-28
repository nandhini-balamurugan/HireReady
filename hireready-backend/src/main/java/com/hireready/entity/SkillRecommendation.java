package com.hireready.entity;

import com.hireready.entity.enums.RecommendationPriority;
import com.hireready.entity.enums.RecommendationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "skill_recommendations",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_student_rec_skill", columnNames = {"student_id", "skill_id"})
        },
        indexes = {
                @Index(name = "idx_sr_student_status", columnList = "student_id, status")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_sr_student"))
    private StudentProfile student;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "skill_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_sr_skill"))
    private Skill skill;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_job_id",
            foreignKey = @ForeignKey(name = "fk_sr_job"))
    private Job sourceJob;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private RecommendationPriority priority = RecommendationPriority.MEDIUM;

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(name = "learning_plan", columnDefinition = "TEXT")
    private String learningPlan;

    @Column(name = "resource_links_json", columnDefinition = "json")
    private String resourceLinksJson;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RecommendationStatus status = RecommendationStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
