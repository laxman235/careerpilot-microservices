package com.careerpilot.common;

/**
 * WHAT: The catalogue of error kinds every CareerPilot service can return.
 *
 * <p>Each constant pairs a stable machine-readable {@code code} (for the
 * frontend / API clients to branch on) with the HTTP status that should go
 * with it, so a "not found" is always 404 everywhere, never 400 in one
 * service and 404 in another.
 *
 * <p>WHY an enum instead of raw strings / ints: the compiler rejects typos,
 * IDE autocomplete lists every option, and adding a new error kind is a
 * deliberate one-line change here instead of a magic string scattered
 * across services. Interview point: enums are also singletons, so they are
 * safe to share between threads with no synchronisation.
 *
 * <p>HOW it is used: services throw {@link ApiException} with one of these
 * codes; the global exception handler (added in a later step) will read
 * {@link #httpStatus()} to set the response status and put {@link #code()}
 * in the {@link ApiResponse} body.
 */
public enum ErrorCode {

    /** Input failed validation, e.g. a blank name or a bad email format. */
    VALIDATION_ERROR(400, "VALIDATION_ERROR"),

    /** No valid login token was sent, or the token has expired. */
    UNAUTHORIZED(401, "UNAUTHORIZED"),

    /** Logged in, but not allowed to do this (e.g. another user's profile). */
    FORBIDDEN(403, "FORBIDDEN"),

    /** The requested job / profile / resume does not exist. */
    NOT_FOUND(404, "NOT_FOUND"),

    /** The request conflicts with current state, e.g. duplicate application. */
    CONFLICT(409, "CONFLICT"),

    /** Unexpected server-side failure; details stay in logs, not the response. */
    INTERNAL_ERROR(500, "INTERNAL_ERROR");

    private final int httpStatus;
    private final String code;

    ErrorCode(int httpStatus, String code) {
        this.httpStatus = httpStatus;
        this.code = code;
    }

    /** HTTP status to return with this error, e.g. 404 for NOT_FOUND. */
    public int httpStatus() {
        return httpStatus;
    }

    /** Stable string code for clients, e.g. "NOT_FOUND". Never rename these. */
    public String code() {
        return code;
    }
}
