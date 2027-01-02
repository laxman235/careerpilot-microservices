package com.careerpilot.job.controller;

import com.careerpilot.job.dto.JobDtos.CreateJobRequest;
import com.careerpilot.job.model.JobPosting;
import com.careerpilot.job.repository.InMemoryJobRepository;
import com.careerpilot.job.service.JobService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHAT: Tests the controller's HTTP contract (status + envelope shape).
 * WHY: Clients depend on 201-on-create and ApiResponse.success=true;
 *      a refactor must not silently change that.
 * HOW: Calls controller methods directly with a real service/repository;
 *      full MockMvc tests come with the JPA step.
 */
class JobControllerTest {

    @Test
    void createReturns201AndSuccessEnvelope() {
        var controller = new JobController(
                new JobService(new InMemoryJobRepository()));
        var response = controller.create(new CreateJobRequest(
                "Java Developer", "Acme", "Remote",
                JobPosting.WorkMode.REMOTE, 4, List.of("Java"), "APIs"));
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().success());
        assertEquals("Java Developer", response.getBody().data().title());
    }
}
