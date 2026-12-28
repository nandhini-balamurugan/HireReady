package com.hireready.repository;

import com.hireready.entity.Skill;
import com.hireready.entity.enums.SkillCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findByCanonicalKey(String canonicalKey);
    Optional<Skill> findByNameIgnoreCase(String name);
    List<Skill> findByCanonicalKeyIn(Collection<String> canonicalKeys);
    List<Skill> findByCategory(SkillCategory category);
    List<Skill> findBySkillFamily(String skillFamily);
}
