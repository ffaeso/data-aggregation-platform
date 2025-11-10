package com.fd.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(name = "PdfUploadResponse", description = "Schema to hold PDF upload response information")
public record PdfUploadResponseDto(
        @Schema(description = "Status of PDF processing", example = "true")
        boolean success,

        @Schema(description = "Response message", example = "PDF processed and saved successfully")
        String message,

        @Schema(description = "Event date extracted from PDF", example = "2026-01-01")
        LocalDate eventDate,

        @Schema(description = "Total number of tickets sold", example = "254")
        Integer totalSalesQuantity,

        @Schema(description = "Total revenue from ticket sales", example = "16247.00")
        BigDecimal totalSalesValue,

        @Schema(description = "Database record ID", example = "1")
        Long reportId
) {}