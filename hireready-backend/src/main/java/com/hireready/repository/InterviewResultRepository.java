package com.hireready.repository;

import com.hireready.entity.InterviewResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewResultRepository extends JpaRepository<InterviewResult, Long> {
    List<InterviewResult> findByStudentIdOrderByAttemptedAtDesc(Long studentId);
    long countByStudentId(Long studentId);
    long countByStudentIdAndIsCorrectTrue(Long studentId);
}
