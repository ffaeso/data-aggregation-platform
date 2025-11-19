package com.fd.backend.service;

import com.fd.backend.dto.ShowRequestDto;
import com.fd.backend.dto.ShowResponseDto;
import com.fd.backend.entity.GoogleAnalyticsMetric;
import com.fd.backend.entity.MetaMetric;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IShowService {

  /**
   * Create a new show.
   *
   * @param show The show to create
   * @return The created show
   */
  ShowResponseDto createShow(ShowRequestDto show);

  /**
   * Get all shows.
   *
   * @return List of all shows
   */
  List<ShowResponseDto> getAllShows();

  /**
   * Update an existing show.
   *
   * @param id The show ID
   * @param request The updated show data
   * @return The updated show
   */
  ShowResponseDto updateShow(Long id, ShowRequestDto request);

  /**
   * Delete a show.
   *
   * @param id The show ID
   */
  void deleteShow(Long id);

  Page<MetaMetric> getMetaMetricsByShowId(Long id, Pageable pageable);

  Page<GoogleAnalyticsMetric> getGoogleAnalyticsMetricsByShowId(Long id, Pageable pageable);
}
