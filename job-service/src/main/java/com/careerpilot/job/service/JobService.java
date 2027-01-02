package com.careerpilot.job.service;

import com.careerpilot.common.ApiException;
import com.careerpilot.common.ErrorCode;
import com.careerpilot.job.dto.JobDtos.CreateJobRequest;
import com.careerpilot.job.dto.JobDtos.JobResponse;
import com.careerpilot.job.model.JobPosting;
import com.careerpilot.job.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * WHAT: Business rules for job postings (create, search, close).
 * WHY: Controllers should only handle HTTP; rules like "title is required"
 *      or "closing a closed job is a conflict" belong in one testable
 *      service layer, reused by any future entry point (Kafka, gRPC...).
 * HOW: Validates input, throws ApiException with an ErrorCode for expected
 *      failures, and delegates storage to JobRepository.
 */
@Service
public class JobService {

    private final JobRepository repository;

    /** Constructor injection: Spring supplies the repository bean. */
    public JobService(JobRepository repository) {
        this.repository = repository;
    }

    public JobResponse create(CreateJobRequest request) {
        requireText(request.title(), "title");
        requireText(request.company(), "company");
        requireText(request.location(), "location");
        if (request.workMode() == null) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "workMode is required");
        }
        if (request.minExperienceYears() < 0) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR,
                    "minExperienceYears must not be negative");
        }
        JobPosting saved = repository.save(new JobPosting(0,
                request.title().trim(), request.company().trim(),
                request.location().trim(), request.workMode(),
                request.minExperienceYears(), request.skills(),
                request.description(), JobPosting.JobStatus.OPEN, Instant.now()));
        return JobResponse.from(saved);
    }

    public JobResponse getById(long id) {
        return JobResponse.from(findOrThrow(id));
    }

    /**
     * Search with optional filters; null/blank filter means "ignore it".
     * onlyOpen defaults to true in the controller so closed jobs do not
     * show up in normal job discovery.
     */
    public List<JobResponse> search(String keyword, String location,
                                    String skill, boolean onlyOpen) {
        return repository.findAll().stream()
                .filter(job -> !onlyOpen || job.status() == JobPosting.JobStatus.OPEN)
                .filter(job -> isBlank(keyword)
                        || job.title().toLowerCase().contains(keyword.toLowerCase())
                        || job.company().toLowerCase().contains(keyword.toLowerCase()))
                .filter(job -> isBlank(location)
                        || job.location().equalsIgnoreCase(location.trim()))
                .filter(job -> isBlank(skill) || job.requiresSkill(skill))
                .map(JobResponse::from)
                .toList();
    }

    /** Closing is a state change, not a delete: history stays for reports. */
    public JobResponse close(long id) {
        JobPosting job = findOrThrow(id);
        if (job.status() == JobPosting.JobStatus.CLOSED) {
            throw ApiException.conflict("Job " + id + " is already closed");
        }
        return JobResponse.from(
                repository.save(job.withStatus(JobPosting.JobStatus.CLOSED)));
    }

    private JobPosting findOrThrow(long id) {
        return repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Job", id));
    }

    private static void requireText(String value, String field) {
        if (isBlank(value)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, field + " is required");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
