package com.hireready.service;

import com.hireready.dto.job.JobResponse;
import com.hireready.entity.Job;

import java.util.List;

public interface JobService {
    List<JobResponse> getOpenJobs(String keyword, String location, Long skillId);
    JobResponse getJobById(Long id);
    JobResponse toJobResponse(Job job);
}
