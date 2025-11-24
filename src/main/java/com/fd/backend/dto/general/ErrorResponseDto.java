package com.fd.backend.dto.general;

import java.time.LocalDateTime;

/**
 * Error response DTO for standardized error responses
 *
 * @param apiPath The API path where the error occurred
 * @param errorCode The HTTP status code
 * @param errorMessage The error message
 * @param errorTime The timestamp when the error occurred
 */
public record ErrorResponseDto(
    String apiPath,
    String errorCode,
    String errorMessage,
    LocalDateTime errorTime
) {}
