package ir.hamedrostamkhani.backend.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard error response returned by the REST API.
 *
 * @param timestamp time at which the error was generated
 * @param status HTTP status code
 * @param error HTTP status description
 * @param message human-readable error message
 * @param path request path
 * @param validationErrors field-level validation errors, when applicable
 */
public record ApiError(

        LocalDateTime timestamp,

        int status,

        String error,

        String message,

        String path,

        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        Map<String, String> validationErrors

) {
}