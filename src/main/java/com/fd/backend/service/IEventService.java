package com.fd.backend.service;

import com.fd.backend.dto.EventRequestDto;
import com.fd.backend.dto.EventResponseDto;
import com.fd.backend.entity.GoogleAnalyticsMetric;
import com.fd.backend.entity.MetaMetric;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IEventService {

  /**
   * Create a new event.
   *
   * @param event The event to create
   * @return The created event
   */
  EventResponseDto createEvent(EventRequestDto event);

  /**
   * Get all events.
   *
   * @return List of all events
   */
  List<EventResponseDto> getAllEvents();

  /**
   * Check if a event name is available (not already taken).
   *
   * @param name The event name to check
   * @return true if the name is available, false if it's already taken
   */
  boolean isEventNameAvailable(String name);

  /**
   * Update an existing event.
   *
   * @param id The event ID
   * @param request The updated event data
   * @return The updated event
   */
  EventResponseDto updateEvent(Long id, EventRequestDto request);

  /**
   * Delete an event.
   *
   * @param id The event ID
   */
  void deleteEvent(Long id);

  Page<MetaMetric> getMetaMetricsByEventId(Long id, Pageable pageable);

  Page<GoogleAnalyticsMetric> getGoogleAnalyticsMetricsByEventId(Long id, Pageable pageable);
}
