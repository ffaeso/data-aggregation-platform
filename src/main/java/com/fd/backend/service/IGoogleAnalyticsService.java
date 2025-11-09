package com.fd.backend.service;

import com.fd.backend.dto.GoogleAnalyticsMetricDto;
import java.util.List;

public interface IGoogleAnalyticsService {
  /**
   * Backfills all GA metrics from the beginning of time
   *
   * @return List of metrics (does not persist)
   */
  List<GoogleAnalyticsMetricDto> fetchHistoricalMetrics();

  /** Backfills all historical Google Analytics Data into the database */
  void backfill();

  /** Syncs Google Analytics data into the database from the latest date to now */
  void syncFromLatestUpdate();
}
