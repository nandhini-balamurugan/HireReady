package com.hireready.controller;

import com.hireready.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health", description = "Service availability check")
public class HealthController {

    @GetMapping
    @Operation(summary = "Check HireReady API status")
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.ok("HireReady API is running", Map.of("status", "UP", "service", "hireready-backend"));
    }
}
