package com.hireready.repository;

import com.hireready.entity.SkillRecommendation;
import com.hireready.entity.enums.RecommendationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillRecommendationRepository extends JpaRepository<SkillRecommendation, Long> {
    List<SkillRecommendation> findByStudentIdOrderByPriorityAscCreatedAtDesc(Long studentId);
    Optional<SkillRecommendation> findByStudentIdAndSkillId(Long studentId, Long skillId);
    long countByStudentIdAndStatus(Long studentId, RecommendationStatus status);
}
