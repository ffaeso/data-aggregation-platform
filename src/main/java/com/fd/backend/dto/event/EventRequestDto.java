package com.fd.backend.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Set;

public record EventRequestDto(
    @NotBlank(message = "event name is required")
        @Size(max = 255, message = "event name must not exceed 255 characters")
        @Schema(description = "Name of the event", example = "Ballet Nights: Decadance")
        String name,
    @Size(max = 1000, message = "description must not exceed 1000 characters")
        @Schema(
            description = "Description of the event",
            example =
                "An electrifying evening of contemporary ballet featuring world-class choreography")
        String description,
    @NotNull(message = "campaign start date is required")
        @Schema(description = "Start date of the marketing campaign", example = "2025-01-15")
        LocalDate campaignStartDate,
    @NotNull(message = "campaign end date is required")
        @Schema(description = "End date of the marketing campaign", example = "2025-02-28")
        LocalDate campaignEndDate,
    @Schema(
            description = "Set of event dates (performance dates)",
            example = "[\"2025-02-01\", \"2025-02-02\", \"2025-02-03\"]")
        Set<LocalDate> eventDates,
    @Schema(
            description = "Set of page paths from Google Analytics to track for this event",
            example =
                "["
                    + "  \"/whats-on/ballet-nights-010-decadance/\","
                    + "  \"/whats-on/ballet-nights-010-decadance/book/1234434/\""
                    + "]")
        Set<String> pagePaths,
    @Schema(
            description = "Set of Meta (Facebook) campaign names to track for this event",
            example =
                "["
                    + "  \"TOF_DECADANCE_13.11.2025\","
                    + "  \"TOF_BNNYD_CBO_Flex\","
                    + "  \"AEW-MB_ATC_CBO\""
                    + "]")
        Set<String> campaigns) {}
