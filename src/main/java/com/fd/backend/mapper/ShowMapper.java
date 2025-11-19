package com.fd.backend.mapper;

import com.fd.backend.dto.ShowRequestDto;
import com.fd.backend.dto.ShowResponseDto;
import com.fd.backend.entity.Show;
import java.util.HashSet;

public class ShowMapper {

  private ShowMapper() {
  }

  public static Show toEntity(ShowRequestDto dto) {
    return Show.builder()
        .name(dto.name())
        .description(dto.description())
        .pagePaths(dto.pagePaths() != null ? dto.pagePaths() : new HashSet<>())
        .campaigns(dto.campaigns() != null ? dto.campaigns() : new HashSet<>())
        .build();
  }

  public static ShowResponseDto toDto(Show show) {
    return new ShowResponseDto(
        show.getId(),
        show.getName(),
        show.getDescription(),
        show.getPagePaths(),
        show.getCampaigns(),
        show.getCreatedAt(),
        show.getCreatedBy(),
        show.getUpdatedAt(),
        show.getUpdatedBy());
  }

  public static void updateEntity(Show show, ShowRequestDto dto) {
    show.setName(dto.name());
    show.setDescription(dto.description());
    show.setPagePaths(dto.pagePaths() != null ? dto.pagePaths() : new HashSet<>());
    show.setCampaigns(dto.campaigns() != null ? dto.campaigns() : new HashSet<>());
  }
}
