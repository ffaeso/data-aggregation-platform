package com.fd.backend.service;

public interface IGoogleAnalyticsService {
  /**
   * This method is used to sync data with Google Analytics platform.
   *
   * <p>It will check if there is data in the database, if there is, it will sync from the latest
   * metric to now() If there is no data in the database, it will backfill all the historic metric
   * data from beginning of time to now()
   */
  void sync();
}
