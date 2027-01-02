package com.careerpilot.job.controller;

import com.careerpilot.common.ApiException;
import com.careerpilot.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * WHAT: Converts ApiException into an ApiResponse.error with the right
 *       HTTP status (404 for NOT_FOUND, 409 for CONFLICT, ...).
 * WHY: One central place for error formatting; controllers and services
 *      just throw, and clients always get the same error JSON shape.
 * HOW: @RestControllerAdvice intercepts exceptions from all controllers.
 *      The status comes from ErrorCode.httpStatus() in the common module.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Object>> handle(ApiException ex) {
        return ResponseEntity.status(ex.errorCode().httpStatus())
                .body(ApiResponse.error(ex.getMessage()));
    }
}
