package com.hireready.entity;

import com.hireready.entity.enums.AnalysisSource;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "resumes", indexes = {
        @Index(name = "idx_resume_student_active", columnList = "student_id, is_active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_resume_student"))
    private StudentProfile student;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "stored_filename", nullable = false, length = 255)
    private String storedFilename;

    @Column(name = "storage_path", nullable = false, length = 500)
    private String storagePath;

    @Column(name = "file_size_bytes", nullable = false)
    private Long fileSizeBytes;

    @Lob
    @Column(name = "raw_text", columnDefinition = "LONGTEXT")
    private String rawText;

    @Column(name = "education_json", columnDefinition = "json")
    private String educationJson;

    @Column(name = "projects_json", columnDefinition = "json")
    private String projectsJson;

    @Column(name = "experience_json", columnDefinition = "json")
    private String experienceJson;

    @Column(name = "certifications_json", columnDefinition = "json")
    private String certificationsJson;

    @Column(name = "quality_score")
    private Integer qualityScore;

    @Column(name = "quality_report_json", columnDefinition = "json")
    private String qualityReportJson;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "analysis_source", nullable = false, length = 20)
    private AnalysisSource analysisSource = AnalysisSource.LOCAL_NLP;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private LocalDateTime uploadedAt;
}
