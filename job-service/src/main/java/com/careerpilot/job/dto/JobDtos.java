package com.careerpilot.job.dto;

import com.careerpilot.job.model.JobPosting;

import java.time.Instant;
import java.util.List;

/**
 * WHAT: Request/response shapes for the job REST API.
 * WHY: DTOs keep the API contract separate from the stored model, so we
 *      can change storage later without breaking clients. Clients also
 *      cannot set server-owned fields like id, status or createdAt.
 * HOW: Jackson converts JSON <-> these records automatically.
 */
public final class JobDtos {

    private JobDtos() { }

    /** Body of POST /api/jobs. workMode is REMOTE, HYBRID or ONSITE. */
    public record CreateJobRequest(
            String title,
            String company,
            String location,
            JobPosting.WorkMode workMode,
            int minExperienceYears,
            List<String> skills,
            String description) { }

    /** What every job endpoint returns inside ApiResponse.data. */
    public record JobResponse(
            long id,
            String title,
            String company,
            String location,
            JobPosting.WorkMode workMode,
            int minExperienceYears,
            List<String> skills,
            String description,
            JobPosting.JobStatus status,
            Instant createdAt) {

        public static JobResponse from(JobPosting job) {
            return new JobResponse(job.id(), job.title(), job.company(),
                    job.location(), job.workMode(), job.minExperienceYears(),
                    job.skills(), job.description(), job.status(), job.createdAt());
        }
    }
}
