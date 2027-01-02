package com.careerpilot.common;

import java.time.Instant;
import java.util.Objects;

/**
 * WHAT: The standard response envelope returned by every CareerPilot API.
 *
 * <p>Every endpoint answers in the same shape:
 * {@code { success, message, data, timestamp }}. The frontend (or any API
 * client) therefore parses one format instead of a different format per
 * service.
 *
 * <p>WHY a Java {@code record}: it is immutable by design, and the compiler
 * generates the constructor, accessors, {@code equals}, {@code hashCode}
 * and {@code toString}. Less boilerplate, and nobody can mutate a response
 * after it is created.
 *
 * <p>HOW to use it: controllers return {@code ApiResponse.success(data)} on
 * the happy path and {@code ApiResponse.error("...")} when something fails.
 * The generic type {@code <T>} is the type of the payload, e.g.
 * {@code ApiResponse<UserProfile>}.
 *
 * @param success   true when the request worked, false when it failed
 * @param message   short human-readable summary, always present
 * @param data      the payload on success; null on error
 * @param timestamp when the response was created (UTC), useful for logs
 */
public record ApiResponse<T>(boolean success, String message, T data, Instant timestamp) {

    /**
     * Compact constructor: runs before the fields are assigned, so it is
     * the right place to reject invalid responses early (fail fast).
     * A blank message would leave API clients guessing what happened, and
     * a missing timestamp is filled in automatically.
     */
    public ApiResponse {
        Objects.requireNonNull(message, "message must not be null");
        if (message.isBlank()) {
            throw new IllegalArgumentException("message must not be blank");
        }
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }

    /** Success response with the default message. */
    public static <T> ApiResponse<T> success(T data) {
        return success("Success", data);
    }

    /** Success response with a custom message, e.g. "Profile updated". */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, Instant.now());
    }

    /**
     * Error response: success=false and data=null, so clients can branch
     * on the success flag and show the message to the user.
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, Instant.now());
    }
}
