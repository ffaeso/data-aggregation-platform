package com.fd.backend.dto;

import java.util.List;

public record BackfillResponseDto(
    boolean success,
    int processedCount,
    int skippedCount,
    List<String> errors
) {}