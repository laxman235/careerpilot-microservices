package com.careerpilot.job.model;

import java.time.Instant;
import java.util.List;

/**
 * WHAT: One job posting as stored by job-service.
 * WHY: A record is immutable, so a posting can be shared between threads
 *      safely; "changing" it (e.g. closing) creates a copy via withStatus.
 * HOW: skills is defensively copied so callers cannot mutate our list.
 */
public record JobPosting(
        long id,
        String title,
        String company,
        String location,
        WorkMode workMode,
        int minExperienceYears,
        List<String> skills,
        String description,
        JobStatus status,
        Instant createdAt) {

    /** Where the job is done; enum prevents free-text typos like "Remtoe". */
    public enum WorkMode { REMOTE, HYBRID, ONSITE }

    /** Lifecycle: a posting is OPEN for applications or CLOSED. */
    public enum JobStatus { OPEN, CLOSED }

    public JobPosting {
        skills = skills == null ? List.of() : List.copyOf(skills);
    }

    /** Returns a copy with a new status (records are immutable). */
    public JobPosting withStatus(JobStatus newStatus) {
        return new JobPosting(id, title, company, location, workMode,
                minExperienceYears, skills, description, newStatus, createdAt);
    }

    /** True if any required skill matches (case-insensitive). */
    public boolean requiresSkill(String skill) {
        return skills.stream().anyMatch(s -> s.equalsIgnoreCase(skill.trim()));
    }
}
