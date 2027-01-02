package com.careerpilot.job.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHAT: Tests the root endpoint response.
 * WHY: The deployed URL must not show Whitelabel Error again.
 * HOW: Calls the controller directly and checks status/service/apis.
 */
class RootControllerTest {

    @Test
    void rootReturnsUpStatusAndApiPaths() {
        var body = new RootController().root();
        assertEquals("UP", body.get("status"));
        assertEquals("careerpilot-job-service", body.get("service"));
        assertTrue(body.get("apis").toString().contains("/api/jobs"));
    }
}
