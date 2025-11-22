package com.fd.backend.controller;

import com.fd.backend.dto.ErrorResponseDto;
import com.fd.backend.dto.EventRequestDto;
import com.fd.backend.dto.EventResponseDto;
import com.fd.backend.service.IEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Event Endpoints", description = "CRUD operations for managing events")
@RestController
@RequestMapping(path = "/api/events", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Slf4j
public class EventController {

  private final IEventService eventService;

  @PostMapping
  @Operation(
      summary = "Create a new event",
      description = "Creates a new event with the provided details",
      responses = {
        @ApiResponse(
            responseCode = "201",
            description = "Event created successfully",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = EventResponseDto.class))),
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
            description = "Event with this name already exists",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
  public ResponseEntity<EventResponseDto> createEvent(@Valid @RequestBody EventRequestDto request) {
    log.info("REST request to create event: {}", request.name());
    EventResponseDto response = eventService.createEvent(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  @Operation(
      summary = "Get all events",
      description = "Retrieves a list of all events",
      responses = {
        @ApiResponse(
            responseCode = "200",
            description = "events retrieved successfully",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    array =
                        @ArraySchema(schema = @Schema(implementation = EventResponseDto.class))))
      })
  public ResponseEntity<List<EventResponseDto>> getAllEvents() {
    log.info("REST request to get all events");
    List<EventResponseDto> events = eventService.getAllEvents();
    return ResponseEntity.ok(events);
  }

  @GetMapping("/check-name")
  @Operation(
      summary = "Check if event name is available",
      description = "Checks if a event name is available (not already taken)",
      responses = {
        @ApiResponse(
            responseCode = "200",
            description = "Name availability check completed",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = Map.class)))
      })
  public ResponseEntity<Map<String, Boolean>> checkEventNameAvailability(
      @Parameter(description = "The event name to check") @RequestParam String name) {
    log.info("REST request to check if event name is available: {}", name);
    boolean available = eventService.isEventNameAvailable(name);
    return ResponseEntity.ok(Map.of("available", available));
  }

  @PutMapping("/{id}")
  @Operation(
      summary = "Update a event",
      description = "Updates an existing event by ID",
      responses = {
        @ApiResponse(
            responseCode = "200",
            description = "Event updated successfully",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = EventResponseDto.class))),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class))),
        @ApiResponse(
            responseCode = "404",
            description = "Event not found or one or more page paths or campaigns not found",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class))),
        @ApiResponse(
            responseCode = "409",
            description = "Event with this name already exists",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
  public ResponseEntity<EventResponseDto> updateEvent(
      @PathVariable Long id, @Valid @RequestBody EventRequestDto request) {
    log.info("REST request to update event with ID: {}", id);
    EventResponseDto response = eventService.updateEvent(id, request);
    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{id}")
  @Operation(
      summary = "Delete a event",
      description = "Deletes a event by ID",
      responses = {
        @ApiResponse(responseCode = "204", description = "Event deleted successfully"),
        @ApiResponse(
            responseCode = "404",
            description = "Event not found",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
  public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
    log.info("REST request to delete event with ID: {}", id);
    eventService.deleteEvent(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}/ga-metrics")
  @Operation(
      summary = "Get GA metrics for a event",
      description =
          """
                      Retrieves paginated Google Analytics metrics for all page paths linked to this event.

                      **Pagination parameters:**
                      - `page` - Page number (0-indexed, default: 0)
                      - `size` - Records per page (default: 50, max recommended: 100)
                      - `sort` - Sort field and direction, format: `field,direction` (default: metricDate,desc)

                      **Examples:**
                      - First page: `?page=0&size=50`
                      - Second page: `?page=1&size=50`
                      - Sort ascending by date: `?sort=metricDate,asc`
                      - Sort by new users descending: `?sort=newUsers,desc`
                      - Combined: `?page=0&size=20&sort=totalUsers,desc`

                      **Available sort fields:** metricDate, newUsers, totalUsers, pagePath""",
      responses = {
        @ApiResponse(responseCode = "200", description = "GA metrics retrieved successfully"),
        @ApiResponse(
            responseCode = "404",
            description = "Event not found",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
  public ResponseEntity<?> getEventGaMetrics(
      @PathVariable Long id,
      @Parameter(hidden = true)
          @PageableDefault(
              page = 0,
              size = 50,
              sort = "metricDate",
              direction = Sort.Direction.DESC)
          Pageable pageable) {
    log.info("REST request to get GA metrics for event with ID: {}", id);
    return ResponseEntity.ok(eventService.getGoogleAnalyticsMetricsByEventId(id, pageable));
  }

  @GetMapping("/{id}/meta-metrics")
  @Operation(
      summary = "Get Meta metrics for a event",
      description =
          """
                      Retrieves paginated Meta (Facebook) advertising metrics for all campaigns linked to this event.

                      **Pagination parameters:**
                      - `page` - Page number (0-indexed, default: 0)
                      - `size` - Records per page (default: 50, max recommended: 100)
                      - `sort` - Sort field and direction, format: `field,direction` (default: metricDate,desc)

                      **Examples:**
                      - First page: `?page=0&size=50`
                      - Second page: `?page=1&size=50`
                      - Sort ascending by date: `?sort=metricDate,asc`
                      - Sort by spend descending: `?sort=spend,desc`
                      - Combined: `?page=0&size=20&sort=addToCart,desc`

                      **Available sort fields:** metricDate, campaignName, spend, addToCart""",
      responses = {
        @ApiResponse(responseCode = "200", description = "Meta metrics retrieved successfully"),
        @ApiResponse(
            responseCode = "404",
            description = "Event not found",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
  public ResponseEntity<?> getEventMetaMetrics(
      @PathVariable Long id,
      @Parameter(hidden = true)
          @PageableDefault(
              page = 0,
              size = 50,
              sort = "metricDate",
              direction = Sort.Direction.DESC)
          Pageable pageable) {
    log.info("REST request to get Meta metrics for event with ID: {}", id);
    return ResponseEntity.ok(eventService.getMetaMetricsByEventId(id, pageable));
  }
}
