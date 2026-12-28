package com.hireready.entity;

import com.hireready.entity.enums.SkillCategory;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "skills", indexes = {
        @Index(name = "idx_skills_family", columnList = "skill_family"),
        @Index(name = "idx_skills_category", columnList = "category")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "canonical_key", nullable = false, unique = true, length = 80)
    private String canonicalKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SkillCategory category;

    @Column(name = "skill_family", length = 50)
    private String skillFamily;

    @Column(name = "aliases_json", columnDefinition = "json")
    private String aliasesJson;
}
