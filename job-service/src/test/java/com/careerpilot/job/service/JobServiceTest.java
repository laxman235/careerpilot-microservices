package com.careerpilot.job.service;

import com.careerpilot.common.ApiException;
import com.careerpilot.job.dto.JobDtos.CreateJobRequest;
import com.careerpilot.job.model.JobPosting;
import com.careerpilot.job.repository.InMemoryJobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHAT: Unit tests for JobService business rules.
 * WHY: Rules (validation, search filters, close-once) are the heart of the
 *      service; testing them directly is fast and needs no Spring context.
 * HOW: A real InMemoryJobRepository is used instead of a mock, so the
 *      service + repository integration is covered too.
 */
class JobServiceTest {

    private JobService service;

    @BeforeEach
    void setUp() {
        service = new JobService(new InMemoryJobRepository());
    }

    private CreateJobRequest javaJob() {
        return new CreateJobRequest("Java Backend Developer", "Acme",
                "Pune", JobPosting.WorkMode.HYBRID, 3,
                List.of("Java", "Spring Boot"), "Build microservices");
    }

    @Test
    void createAssignsIdAndOpenStatus() {
        var created = service.create(javaJob());
        assertTrue(created.id() > 0);
        assertEquals(JobPosting.JobStatus.OPEN, created.status());
        assertEquals(created, service.getById(created.id()));
    }

    @Test
    void createRejectsBlankTitle() {
        var bad = new CreateJobRequest(" ", "Acme", "Pune",
                JobPosting.WorkMode.REMOTE, 0, List.of(), "");
        ApiException ex = assertThrows(ApiException.class, () -> service.create(bad));
        assertEquals(400, ex.errorCode().httpStatus());
    }

    @Test
    void searchFiltersBySkillAndLocation() {
        service.create(javaJob());
        service.create(new CreateJobRequest("React Developer", "Beta",
                "Mumbai", JobPosting.WorkMode.ONSITE, 2,
                List.of("React"), "UI work"));
        assertEquals(1, service.search(null, "pune", "java", true).size());
        assertEquals(2, service.search(null, null, null, true).size());
    }

    @Test
    void closeHidesJobAndSecondCloseConflicts() {
        var created = service.create(javaJob());
        service.close(created.id());
        assertTrue(service.search(null, null, null, true).isEmpty());
        assertEquals(1, service.search(null, null, null, false).size());
        ApiException ex = assertThrows(ApiException.class,
                () -> service.close(created.id()));
        assertEquals(409, ex.errorCode().httpStatus());
    }

    @Test
    void missingJobIsNotFound() {
        ApiException ex = assertThrows(ApiException.class, () -> service.getById(999));
        assertEquals(404, ex.errorCode().httpStatus());
    }
}
