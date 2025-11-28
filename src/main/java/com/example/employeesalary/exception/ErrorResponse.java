package com.example.employeesalary.exception;

import java.time.OffsetDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standardized error response structure for API endpoints.
 *
 * Used by {@link ApiExceptionHandler} to provide consistent error responses
 * across all endpoints.
 * Contains timestamp, HTTP status, error type, message, request path, and
 * detailed error descriptions.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private OffsetDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private List<String> details;
}
