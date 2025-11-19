package com.fd.backend.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record ShowResponseDto(
    Long id,
    String name,
    String description,
    Set<String> pagePaths,
    Set<String> campaigns,
    LocalDateTime createdAt,
    String createdBy,
    LocalDateTime updatedAt,
    String updatedBy) {}
