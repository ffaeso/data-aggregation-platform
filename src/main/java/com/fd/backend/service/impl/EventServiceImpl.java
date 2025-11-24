package com.fd.backend.service.impl;

import com.fd.backend.dto.event.EventRequestDto;
import com.fd.backend.dto.event.EventResponseDto;
import com.fd.backend.entity.GoogleAnalyticsMetric;
import com.fd.backend.entity.MetaMetric;
import com.fd.backend.exception.ResourceAlreadyExistsException;
import com.fd.backend.exception.ResourceNotFoundException;
import com.fd.backend.mapper.EventMapper;
import com.fd.backend.repository.EventRepository;
import com.fd.backend.repository.GoogleAnalyticsMetricRepository;
import com.fd.backend.repository.MetaMetricRepository;
import com.fd.backend.service.IEventService;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceImpl implements IEventService {

  private final EventRepository eventRepository;
  private final GoogleAnalyticsMetricRepository gaMetricRepository;
  private final MetaMetricRepository metaMetricRepository;

  @Override
  @Transactional
  public EventResponseDto createEvent(EventRequestDto request) {
    log.info("Creating new event: {}", request.name());

    eventRepository
        .findByName(request.name())
        .ifPresent(
            _ -> {
              throw new ResourceAlreadyExistsException("Event", "name", request.name());
            });

    validatePagePathsAndCampaigns(request);

    return EventMapper.toDto(eventRepository.save(EventMapper.toEntity(request)));
  }

  @Override
  @Transactional(readOnly = true)
  public List<EventResponseDto> getAllEvents() {
    log.info("Fetching all events");
    return eventRepository.findAll().stream().map(EventMapper::toDto).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public EventResponseDto getEventById(Long id) {
    log.info("Fetching event with ID: {}", id);
    return eventRepository
        .findById(id)
        .map(EventMapper::toDto)
        .orElseThrow(() -> new ResourceNotFoundException("Event", "id", id));
  }

  @Override
  @Transactional(readOnly = true)
  public boolean isEventNameAvailable(String name) {
    log.info("Checking if event name is available: {}", name);
    return !eventRepository.existsByName(name);
  }

  @Override
  @Transactional
  public EventResponseDto updateEvent(Long id, EventRequestDto request) {
    log.info("Updating event with ID: {}", id);

    validatePagePathsAndCampaigns(request);

    return eventRepository
        .findById(id)
        .map(
            existingevent -> {
              // check if name is being changed and if new name already exists
              if (!existingevent.getName().equals(request.name())) {
                eventRepository
                    .findByName(request.name())
                    .ifPresent(
                        _ -> {
                          throw new ResourceAlreadyExistsException("Event", "name", request.name());
                        });
              }

              EventMapper.updateEntity(existingevent, request);
              return EventMapper.toDto(eventRepository.save(existingevent));
            })
        .orElseThrow(() -> new ResourceNotFoundException("Event", "id", id));
  }

  @Override
  @Transactional
  public void deleteEvent(Long id) {
    log.info("Deleting event with ID: {}", id);

    eventRepository
        .findById(id)
        .ifPresentOrElse(
            eventRepository::delete,
            () -> {
              throw new ResourceNotFoundException("Event", "id", id);
            });
  }

  @Override
  public List<MetaMetric> getMetaMetricsByEventId(Long id) {
    return eventRepository
        .findById(id)
        .map(
            event ->
                event.getCampaigns().isEmpty()
                    ? List.<MetaMetric>of()
                    : metaMetricRepository.findByCampaignNameIsIn(event.getCampaigns()))
        .orElseThrow(() -> new ResourceNotFoundException("Event", "id", id));
  }

  @Override
  public List<GoogleAnalyticsMetric> getGoogleAnalyticsMetricsByEventId(Long id) {
    return eventRepository
        .findById(id)
        .map(
            event ->
                event.getPagePaths().isEmpty()
                    ? List.<GoogleAnalyticsMetric>of()
                    : gaMetricRepository.findByPagePathIsIn(event.getPagePaths()))
        .orElseThrow(() -> new ResourceNotFoundException("Event", "id", id));
  }

  private void validatePagePathsAndCampaigns(EventRequestDto request) {
    if (request.pagePaths() != null && !request.pagePaths().isEmpty()) {
      Set<String> invalidPagePaths =
          request.pagePaths().stream()
              .filter(pagePath -> !gaMetricRepository.existsByPagePath(pagePath))
              .collect(Collectors.toSet());

      if (!invalidPagePaths.isEmpty()) {
        throw new ResourceNotFoundException(
            "Page path(s) not found in GA metrics: " + String.join(", ", invalidPagePaths));
      }
    }

    if (request.campaigns() != null && !request.campaigns().isEmpty()) {
      Set<String> invalidCampaigns =
          request.campaigns().stream()
              .filter(campaign -> !metaMetricRepository.existsByCampaignName(campaign))
              .collect(Collectors.toSet());

      if (!invalidCampaigns.isEmpty()) {
        throw new ResourceNotFoundException(
            "Campaign(s) not found in Meta metrics: " + String.join(", ", invalidCampaigns));
      }
    }
  }
}
