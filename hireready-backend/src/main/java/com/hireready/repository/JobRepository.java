package com.hireready.repository;

import com.hireready.entity.Job;
import com.hireready.entity.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByStatusOrderByCreatedAtDesc(JobStatus status);
    List<Job> findByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);
    long countByStatus(JobStatus status);
}
