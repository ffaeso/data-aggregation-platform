package com.fd.backend.controller;

import com.fd.backend.dto.ErrorResponseDto;
import com.fd.backend.dto.ShowRequestDto;
import com.fd.backend.dto.ShowResponseDto;
import com.fd.backend.service.IShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Show Endpoints", description = "CRUD operations for managing shows")
@RestController
@RequestMapping(path = "/api/shows", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Slf4j
public class ShowController {

  private final IShowService showService;

  @PostMapping
  @Operation(
      summary = "Create a new show",
      description = "Creates a new show with the provided details",
      responses = {
        @ApiResponse(
            responseCode = "201",
            description = "Show created successfully",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ShowResponseDto.class))),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class))),
        @ApiResponse(
            responseCode = "404",
            description = "One or more page paths or campaigns not found",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class))),
        @ApiResponse(
            responseCode = "409",
            description = "Show with this name already exists",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
  public ResponseEntity<ShowResponseDto> createShow(@Valid @RequestBody ShowRequestDto request) {
    log.info("REST request to create show: {}", request.name());
    ShowResponseDto response = showService.createShow(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  @Operation(
      summary = "Get all shows",
      description = "Retrieves a list of all shows",
      responses = {
        @ApiResponse(
            responseCode = "200",
            description = "Shows retrieved successfully",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = ShowResponseDto.class))))
      })
  public ResponseEntity<List<ShowResponseDto>> getAllShows() {
    log.info("REST request to get all shows");
    List<ShowResponseDto> shows = showService.getAllShows();
    return ResponseEntity.ok(shows);
  }

  @PutMapping("/{id}")
  @Operation(
      summary = "Update a show",
      description = "Updates an existing show by ID",
      responses = {
        @ApiResponse(
            responseCode = "200",
            description = "Show updated successfully",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ShowResponseDto.class))),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class))),
        @ApiResponse(
            responseCode = "404",
            description = "Show not found or one or more page paths or campaigns not found",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class))),
        @ApiResponse(
            responseCode = "409",
            description = "Show with this name already exists",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
  public ResponseEntity<ShowResponseDto> updateShow(
      @PathVariable Long id, @Valid @RequestBody ShowRequestDto request) {
    log.info("REST request to update show with ID: {}", id);
    ShowResponseDto response = showService.updateShow(id, request);
    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{id}")
  @Operation(
      summary = "Delete a show",
      description = "Deletes a show by ID",
      responses = {
        @ApiResponse(responseCode = "204", description = "Show deleted successfully"),
        @ApiResponse(
            responseCode = "404",
            description = "Show not found",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
  public ResponseEntity<Void> deleteShow(@PathVariable Long id) {
    log.info("REST request to delete show with ID: {}", id);
    showService.deleteShow(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}/ga-metrics")
  @Operation(
      summary = "Get GA metrics for a show",
      description =
          "Retrieves paginated Google Analytics metrics for all page paths linked to this show.\n\n"
              + "**Pagination parameters:**\n"
              + "- `page` - Page number (0-indexed, default: 0)\n"
              + "- `size` - Records per page (default: 50, max recommended: 100)\n"
              + "- `sort` - Sort field and direction, format: `field,direction` (default: metricDate,desc)\n\n"
              + "**Examples:**\n"
              + "- First page: `?page=0&size=50`\n"
              + "- Second page: `?page=1&size=50`\n"
              + "- Sort ascending by date: `?sort=metricDate,asc`\n"
              + "- Sort by new users descending: `?sort=newUsers,desc`\n"
              + "- Combined: `?page=0&size=20&sort=totalUsers,desc`\n\n"
              + "**Available sort fields:** metricDate, newUsers, totalUsers, pagePath",
      responses = {
        @ApiResponse(responseCode = "200", description = "GA metrics retrieved successfully"),
        @ApiResponse(
            responseCode = "404",
            description = "Show not found",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
  public ResponseEntity<?> getShowGaMetrics(
      @PathVariable Long id,
      @Parameter(hidden = true)
          @PageableDefault(
              page = 0,
              size = 50,
              sort = "metricDate",
              direction = Sort.Direction.DESC)
          Pageable pageable) {
    log.info("REST request to get GA metrics for show with ID: {}", id);
    return ResponseEntity.ok(showService.getGoogleAnalyticsMetricsByShowId(id, pageable));
  }

  @GetMapping("/{id}/meta-metrics")
  @Operation(
      summary = "Get Meta metrics for a show",
      description =
          "Retrieves paginated Meta (Facebook) advertising metrics for all campaigns linked to this show.\n\n"
              + "**Pagination parameters:**\n"
              + "- `page` - Page number (0-indexed, default: 0)\n"
              + "- `size` - Records per page (default: 50, max recommended: 100)\n"
              + "- `sort` - Sort field and direction, format: `field,direction` (default: metricDate,desc)\n\n"
              + "**Examples:**\n"
              + "- First page: `?page=0&size=50`\n"
              + "- Second page: `?page=1&size=50`\n"
              + "- Sort ascending by date: `?sort=metricDate,asc`\n"
              + "- Sort by spend descending: `?sort=spend,desc`\n"
              + "- Combined: `?page=0&size=20&sort=addToCart,desc`\n\n"
              + "**Available sort fields:** metricDate, campaignName, spend, addToCart",
      responses = {
        @ApiResponse(responseCode = "200", description = "Meta metrics retrieved successfully"),
        @ApiResponse(
            responseCode = "404",
            description = "Show not found",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
  public ResponseEntity<?> getShowMetaMetrics(
      @PathVariable Long id,
      @Parameter(hidden = true)
          @PageableDefault(
              page = 0,
              size = 50,
              sort = "metricDate",
              direction = Sort.Direction.DESC)
          Pageable pageable) {
    log.info("REST request to get Meta metrics for show with ID: {}", id);
    return ResponseEntity.ok(showService.getMetaMetricsByShowId(id, pageable));
  }
}
