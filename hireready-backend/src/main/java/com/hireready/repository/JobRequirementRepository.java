package com.hireready.repository;

import com.hireready.entity.JobRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobRequirementRepository extends JpaRepository<JobRequirement, Long> {
    List<JobRequirement> findByJobId(Long jobId);
    void deleteByJobId(Long jobId);
}
