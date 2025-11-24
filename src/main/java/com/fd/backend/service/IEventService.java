package com.fd.backend.service;

import com.fd.backend.dto.event.EventRequestDto;
import com.fd.backend.dto.event.EventResponseDto;
import com.fd.backend.entity.GoogleAnalyticsMetric;
import com.fd.backend.entity.MetaMetric;
import java.util.List;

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
   * Get event by ID.
   *
   * @param id The event ID
   * @return The event
   */
  EventResponseDto getEventById(Long id);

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

  List<MetaMetric> getMetaMetricsByEventId(Long id);

  List<GoogleAnalyticsMetric> getGoogleAnalyticsMetricsByEventId(Long id);
}
