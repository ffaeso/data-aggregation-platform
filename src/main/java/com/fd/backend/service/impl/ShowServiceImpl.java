package com.fd.backend.service.impl;

import com.fd.backend.dto.ShowRequestDto;
import com.fd.backend.dto.ShowResponseDto;
import com.fd.backend.entity.GoogleAnalyticsMetric;
import com.fd.backend.entity.MetaMetric;
import com.fd.backend.exception.ResourceAlreadyExistsException;
import com.fd.backend.exception.ResourceNotFoundException;
import com.fd.backend.mapper.ShowMapper;
import com.fd.backend.repository.GoogleAnalyticsMetricRepository;
import com.fd.backend.repository.MetaMetricRepository;
import com.fd.backend.repository.ShowRepository;
import com.fd.backend.service.IShowService;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShowServiceImpl implements IShowService {

  private final ShowRepository showRepository;
  private final GoogleAnalyticsMetricRepository gaMetricRepository;
  private final MetaMetricRepository metaMetricRepository;

  @Override
  @Transactional
  public ShowResponseDto createShow(ShowRequestDto request) {
    log.info("Creating new show: {}", request.name());

    showRepository
        .findByName(request.name())
        .ifPresent(
            existing -> {
              throw new ResourceAlreadyExistsException("Show", "name", request.name());
            });

    validatePagePathsAndCampaigns(request);

    return ShowMapper.toDto(showRepository.save(ShowMapper.toEntity(request)));
  }

  @Override
  @Transactional(readOnly = true)
  public List<ShowResponseDto> getAllShows() {
    log.info("Fetching all shows");
    return showRepository.findAll().stream().map(ShowMapper::toDto).toList();
  }

  @Override
  @Transactional
  public ShowResponseDto updateShow(Long id, ShowRequestDto request) {
    log.info("Updating show with ID: {}", id);

    validatePagePathsAndCampaigns(request);

    return showRepository
        .findById(id)
        .map(
            existingShow -> {
              // check if name is being changed and if new name already exists
              if (!existingShow.getName().equals(request.name())) {
                showRepository
                    .findByName(request.name())
                    .ifPresent(
                        duplicate -> {
                          throw new ResourceAlreadyExistsException("Show", "name", request.name());
                        });
              }

              ShowMapper.updateEntity(existingShow, request);
              return ShowMapper.toDto(showRepository.save(existingShow));
            })
        .orElseThrow(() -> new ResourceNotFoundException("Show", "id", id));
  }

  @Override
  @Transactional
  public void deleteShow(Long id) {
    log.info("Deleting show with ID: {}", id);

    showRepository
        .findById(id)
        .ifPresentOrElse(
            showRepository::delete,
            () -> {
              throw new ResourceNotFoundException("Show", "id", id);
            });
  }

  @Override
  public Page<MetaMetric> getMetaMetricsByShowId(Long id, Pageable pageable) {
    return showRepository
        .findById(id)
        .map(
            show ->
                show.getCampaigns().isEmpty()
                    ? Page.<MetaMetric>empty(pageable)
                    : metaMetricRepository.findByCampaignNameIsIn(show.getCampaigns(), pageable))
        .orElseThrow(() -> new ResourceNotFoundException("Show", "id", id));
  }

  @Override
  public Page<GoogleAnalyticsMetric> getGoogleAnalyticsMetricsByShowId(Long id, Pageable pageable) {
    return showRepository
        .findById(id)
        .map(
            show ->
                show.getPagePaths().isEmpty()
                    ? Page.<GoogleAnalyticsMetric>empty(pageable)
                    : gaMetricRepository.findByPagePathIsIn(show.getPagePaths(), pageable))
        .orElseThrow(() -> new ResourceNotFoundException("Show", "id", id));
  }

  private void validatePagePathsAndCampaigns(ShowRequestDto request) {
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
