package com.fd.backend.dto;

import org.springframework.http.HttpStatus;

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
    HttpStatus errorCode,
    String errorMessage,
    LocalDateTime errorTime
) {}
