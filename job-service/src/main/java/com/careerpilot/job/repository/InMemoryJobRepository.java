package com.careerpilot.job.repository;

import com.careerpilot.job.model.JobPosting;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * WHAT: In-memory JobRepository backed by a ConcurrentHashMap.
 * WHY: Lets the service run and be tested today without a database.
 *      ConcurrentHashMap + AtomicLong make it thread-safe, because many
 *      request threads hit the repository at the same time.
 * HOW: Ids come from an AtomicLong counter; findAll returns newest first.
 *      Data is lost on restart — acceptable until the JPA step.
 */
@Repository
public class InMemoryJobRepository implements JobRepository {

    private final ConcurrentHashMap<Long, JobPosting> store = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public JobPosting save(JobPosting job) {
        // id 0 means "new posting": assign the next id. Otherwise update.
        JobPosting toStore = job.id() == 0
                ? new JobPosting(nextId.getAndIncrement(), job.title(), job.company(),
                        job.location(), job.workMode(), job.minExperienceYears(),
                        job.skills(), job.description(), job.status(), job.createdAt())
                : job;
        store.put(toStore.id(), toStore);
        return toStore;
    }

    @Override
    public Optional<JobPosting> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<JobPosting> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(JobPosting::createdAt).reversed())
                .toList();
    }
}
