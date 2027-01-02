package com.careerpilot.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link ApiResponse}.
 *
 * WHY: this class is used by every service, so its contract (success flag,
 * message, data, timestamp) must never break silently. These tests run in
 * milliseconds and need no Spring context or database.
 */
class ApiResponseTest {

    @Test
    void successWrapsDataWithDefaultMessage() {
        ApiResponse<String> response = ApiResponse.success("profile-data");

        assertTrue(response.success());
        assertEquals("Success", response.message());
        assertEquals("profile-data", response.data());
        assertNotNull(response.timestamp());
    }

    @Test
    void errorHasNoData() {
        ApiResponse<Object> response = ApiResponse.error("User not found");

        assertFalse(response.success());
        assertEquals("User not found", response.message());
        assertNull(response.data());
    }

    @Test
    void blankMessageIsRejected() {
        // Fail fast: a response without a message helps nobody.
        assertThrows(IllegalArgumentException.class, () -> ApiResponse.error("  "));
    }
}
