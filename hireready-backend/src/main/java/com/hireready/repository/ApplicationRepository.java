package com.hireready.repository;

import com.hireready.entity.Application;
import com.hireready.entity.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStudentIdOrderByAppliedAtDesc(Long studentId);
    List<Application> findByJobIdOrderByMatchScoreDesc(Long jobId);
    List<Application> findByJobRecruiterIdOrderByAppliedAtDesc(Long recruiterId);
    Optional<Application> findByJobIdAndStudentId(Long jobId, Long studentId);
    boolean existsByJobIdAndStudentId(Long jobId, Long studentId);
    long countByStatus(ApplicationStatus status);
    long countByStudentId(Long studentId);
    long countByJobId(Long jobId);
}
