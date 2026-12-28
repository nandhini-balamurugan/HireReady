package com.hireready.controller;

import com.hireready.common.ApiResponse;
import com.hireready.dto.job.JobResponse;
import com.hireready.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Tag(name = "Jobs", description = "Public job browsing and search")
public class JobController {

    private final JobService jobService;

    @GetMapping
    @Operation(summary = "Search open job postings by keyword, location, or skill")
    public ApiResponse<List<JobResponse>> listOpenJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Long skillId) {
        return ApiResponse.ok(jobService.getOpenJobs(keyword, location, skillId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get details of a specific job posting")
    public ApiResponse<JobResponse> getJob(@PathVariable Long id) {
        return ApiResponse.ok(jobService.getJobById(id));
    }
}
