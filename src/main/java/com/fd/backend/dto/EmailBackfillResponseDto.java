package com.fd.backend.dto;

import java.time.LocalDate;
import java.util.List;

public record EmailBackfillResponseDto(
    boolean success,
    int processedCount,
    int skippedCount,
    LocalDate fromDate,
    LocalDate toDate,
    List<String> errors
) {}