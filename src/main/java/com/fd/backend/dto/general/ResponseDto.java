package com.fd.backend.dto.general;

/**
 * Generic response DTO for successful API responses
 *
 * @param statusCode The HTTP status code (e.g., "200", "201")
 * @param statusMsg The success message
 */
public record ResponseDto(String statusCode, String statusMsg) {}
