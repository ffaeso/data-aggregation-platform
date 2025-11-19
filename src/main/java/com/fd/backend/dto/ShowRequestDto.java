package com.fd.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record ShowRequestDto(
    @NotBlank(message = "show name is required")
        @Size(max = 255, message = "show name must not exceed 255 characters")
        @Schema(
            description = "Name of the show",
            example = "Ballet Nights: Decadance")
        String name,
    @Size(max = 1000, message = "description must not exceed 1000 characters")
        @Schema(
            description = "Description of the show",
            example =
                "An electrifying evening of contemporary ballet featuring world-class choreography")
        String description,
    @Schema(
        description = "Set of page paths from Google Analytics to track for this show",
        example =
            "[" +
            "  \"/whats-on/ballet-nights-010-decadance/\"," +
            "  \"/whats-on/ballet-nights-010-decadance/book/1234434/\"" +
            "]")
        Set<String> pagePaths,
    @Schema(
        description = "Set of Meta (Facebook) campaign names to track for this show",
        example =
            "[" +
            "  \"TOF_DECADANCE_13.11.2025\"," +
            "  \"TOF_BNNYD_CBO_Flex\"," +
            "  \"AEW-MB_ATC_CBO\"" +
            "]")
        Set<String> campaigns) {}
