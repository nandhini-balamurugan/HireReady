package com.hireready.repository;

import com.hireready.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByStudentIdOrderByUploadedAtDesc(Long studentId);
    Optional<Resume> findFirstByStudentIdAndIsActiveTrueOrderByUploadedAtDesc(Long studentId);
}
