package com.hireready.entity;

import com.hireready.entity.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_application_job_student", columnNames = {"job_id", "student_id"})
        },
        indexes = {
                @Index(name = "idx_app_student_status", columnList = "student_id, status"),
                @Index(name = "idx_app_job_score", columnList = "job_id, match_score")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_app_job"))
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_app_student"))
    private StudentProfile student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_app_resume"))
    private Resume resume;

    @Builder.Default
    @Column(name = "match_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal matchScore = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "exact_match_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal exactMatchScore = BigDecimal.ZERO;

    @Column(name = "matched_skills_json", columnDefinition = "json")
    private String matchedSkillsJson;

    @Column(name = "missing_skills_json", columnDefinition = "json")
    private String missingSkillsJson;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApplicationStatus status = ApplicationStatus.APPLIED;

    @Column(name = "recruiter_notes", columnDefinition = "TEXT")
    private String recruiterNotes;

    @CreationTimestamp
    @Column(name = "applied_at", nullable = false, updatable = false)
    private LocalDateTime appliedAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
