package com.careerpilot.job.repository;

import com.careerpilot.job.model.JobPosting;

import java.util.List;
import java.util.Optional;

/**
 * WHAT: Storage contract for job postings.
 * WHY: The service depends on this interface, not on a database. Today an
 *      in-memory map implements it; tomorrow Spring Data JPA can, with
 *      zero changes to service/controller code (dependency inversion —
 *      a favourite interview topic).
 */
public interface JobRepository {
    JobPosting save(JobPosting job);
    Optional<JobPosting> findById(long id);
    List<JobPosting> findAll();
}
