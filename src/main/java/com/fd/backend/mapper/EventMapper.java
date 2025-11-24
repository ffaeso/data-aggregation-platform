package com.fd.backend.mapper;

import com.fd.backend.dto.event.EventRequestDto;
import com.fd.backend.dto.event.EventResponseDto;
import com.fd.backend.entity.Event;

public class EventMapper {

  private EventMapper() {}

  public static Event toEntity(EventRequestDto dto) {
    return Event.builder()
        .name(dto.name())
        .description(dto.description())
        .pagePaths(dto.pagePaths())
        .campaigns(dto.campaigns())
        .campaignStartDate(dto.campaignStartDate())
        .campaignEndDate(dto.campaignEndDate())
        .eventDates(dto.eventDates())
        .build();
  }

  public static EventResponseDto toDto(Event event) {
    return new EventResponseDto(
        event.getId(),
        event.getName(),
        event.getDescription(),
        event.getCampaignStartDate(),
        event.getCampaignEndDate(),
        event.getEventDates(),
        event.getPagePaths(),
        event.getCampaigns(),
        event.getCreatedAt(),
        event.getCreatedBy(),
        event.getUpdatedAt(),
        event.getUpdatedBy());
  }

  public static void updateEntity(Event event, EventRequestDto dto) {
    event.setName(dto.name());
    event.setDescription(dto.description());
    event.setCampaignStartDate(dto.campaignStartDate());
    event.setCampaignEndDate(dto.campaignEndDate());
    event.setEventDates(dto.eventDates());
    event.setPagePaths(dto.pagePaths());
    event.setCampaigns(dto.campaigns());
  }
}
