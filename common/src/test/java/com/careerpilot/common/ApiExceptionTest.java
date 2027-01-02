package com.careerpilot.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * WHAT: Unit tests for {@link ApiException} and {@link ErrorCode}.
 *
 * <p>WHY: these types decide the HTTP status every client sees. If NOT_FOUND
 * ever stopped mapping to 404, every service would break at once, so the
 * mapping is locked down by tests. The tests are plain JUnit (no Spring
 * context), so they run in milliseconds.
 *
 * <p>HOW: each test checks one behaviour — status mapping, the convenience
 * factories, and rejecting invalid input early (fail fast).
 */
class ApiExceptionTest {

    @Test
    void errorCodesMapToExpectedHttpStatuses() {
        assertEquals(400, ErrorCode.VALIDATION_ERROR.httpStatus());
        assertEquals(401, ErrorCode.UNAUTHORIZED.httpStatus());
        assertEquals(403, ErrorCode.FORBIDDEN.httpStatus());
        assertEquals(404, ErrorCode.NOT_FOUND.httpStatus());
        assertEquals(409, ErrorCode.CONFLICT.httpStatus());
        assertEquals(500, ErrorCode.INTERNAL_ERROR.httpStatus());
    }

    @Test
    void notFoundFactoryBuildsClearMessageAndCode() {
        ApiException ex = ApiException.notFound("Job", 42);

        assertEquals(ErrorCode.NOT_FOUND, ex.errorCode());
        assertEquals("Job 42 not found", ex.getMessage());
    }

    @Test
    void conflictFactoryKeepsMessage() {
        ApiException ex = ApiException.conflict("Already applied to this job");

        assertEquals(ErrorCode.CONFLICT, ex.errorCode());
        assertEquals("Already applied to this job", ex.getMessage());
    }

    @Test
    void blankMessageIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new ApiException(ErrorCode.NOT_FOUND, "  "));
    }

    @Test
    void nullErrorCodeIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new ApiException(null, "something failed"));
    }
}
