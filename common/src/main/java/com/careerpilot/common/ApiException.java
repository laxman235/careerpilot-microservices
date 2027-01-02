package com.careerpilot.common;

import java.util.Objects;

/**
 * WHAT: The one exception type CareerPilot services throw for expected,
 * business-level failures (job not found, duplicate application, ...).
 *
 * <p>WHY a custom exception instead of throwing {@code RuntimeException}
 * everywhere: a plain RuntimeException carries only a message, so the API
 * layer cannot tell a 404 from a 409 without parsing message text. Carrying
 * an {@link ErrorCode} makes the HTTP status and the client-facing code
 * explicit and testable.
 *
 * <p>WHY it extends {@code RuntimeException} (unchecked) rather than
 * {@code Exception} (checked): service code should not be forced to declare
 * {@code throws} on every method for errors it cannot recover from locally.
 * The exception bubbles up to one global handler
 * ({@code @RestControllerAdvice}, added in a later step), which converts it
 * into an {@link ApiResponse#error(String)} with the right HTTP status.
 * Interview point: checked exceptions are for recoverable conditions the
 * caller must handle; business rule failures are handled centrally, so
 * unchecked fits.
 *
 * <p>HOW to use it:
 * <pre>{@code
 * throw new ApiException(ErrorCode.NOT_FOUND, "Job 42 not found");
 * throw ApiException.notFound("Job", 42);
 * }</pre>
 */
public class ApiException extends RuntimeException {

    private final ErrorCode errorCode;

    /**
     * @param errorCode which kind of error this is; decides the HTTP status
     * @param message   human-readable detail, safe to show to API clients
     *                  (never put passwords, tokens or SQL in here)
     */
    public ApiException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = Objects.requireNonNull(errorCode, "errorCode must not be null");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message must not be blank");
        }
    }

    /** The error kind, used by the global handler to build the response. */
    public ErrorCode errorCode() {
        return errorCode;
    }

    /** Convenience factory so call sites read clearly: {@code ApiException.notFound("Job", 42)}. */
    public static ApiException notFound(String resource, Object id) {
        return new ApiException(ErrorCode.NOT_FOUND, resource + " " + id + " not found");
    }

    /** Convenience factory for state conflicts, e.g. applying twice to one job. */
    public static ApiException conflict(String message) {
        return new ApiException(ErrorCode.CONFLICT, message);
    }
}
