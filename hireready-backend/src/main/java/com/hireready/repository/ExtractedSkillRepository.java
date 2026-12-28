package com.hireready.repository;

import com.hireready.entity.ExtractedSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExtractedSkillRepository extends JpaRepository<ExtractedSkill, Long> {
    List<ExtractedSkill> findByResumeId(Long resumeId);
    void deleteByResumeId(Long resumeId);
}
