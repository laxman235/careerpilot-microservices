package com.careerpilot.job.controller;

import com.careerpilot.common.ApiResponse;
import com.careerpilot.job.dto.JobDtos.CreateJobRequest;
import com.careerpilot.job.dto.JobDtos.JobResponse;
import com.careerpilot.job.service.JobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * WHAT: REST endpoints for jobs under /api/jobs.
 * WHY: Thin HTTP layer only — parse request, call JobService, wrap the
 *      result in the common ApiResponse envelope so every CareerPilot
 *      service answers in the same JSON shape.
 * HOW: POST creates (201), GET lists/searches, GET /{id} reads one,
 *      POST /{id}/close closes a posting. Errors are converted centrally
 *      by GlobalExceptionHandler, so no try/catch here.
 */
@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService service;

    public JobController(JobService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<JobResponse>> create(
            @RequestBody CreateJobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Job created", service.create(request)));
    }

    @GetMapping
    public ApiResponse<List<JobResponse>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String skill,
            @RequestParam(defaultValue = "true") boolean onlyOpen) {
        return ApiResponse.success(service.search(keyword, location, skill, onlyOpen));
    }

    @GetMapping("/{id}")
    public ApiResponse<JobResponse> getById(@PathVariable long id) {
        return ApiResponse.success(service.getById(id));
    }

    @PostMapping("/{id}/close")
    public ApiResponse<JobResponse> close(@PathVariable long id) {
        return ApiResponse.success("Job closed", service.close(id));
    }
}
