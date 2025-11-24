package com.fd.backend.dto.event;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public record EventResponseDto(
    Long id,
    String name,
    String description,
    LocalDate campaignStartDate,
    LocalDate campaignEndDate,
    Set<LocalDate> eventDates,
    Set<String> pagePaths,
    Set<String> campaigns,
    LocalDateTime createdAt,
    String createdBy,
    LocalDateTime updatedAt,
    String updatedBy) {}
