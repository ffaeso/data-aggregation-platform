package com.fd.backend.service;

public interface IMetaMetricsService {
  /**
   * Syncs Meta Marketing API data with the local database.
   *
   * <p>This method runs as a scheduled task daily at 3am UK time.
   *
   * <p><b>Sync behavior:</b>
   *
   * <ul>
   *   <li>If database is empty: Backfills from 2025-10-10 to today
   *   <li>If database has data: Re-syncs from (latest date - 1 day) to today
   *   <li>Uses UPSERT to update existing records and insert new ones
   * </ul>
   *
   * <p><b>Schedule:</b> Daily at 3am UK time (cron: "0 0 3 * * *", zone: "Europe/London")
   *
   * <p><b>Data scope:</b> Aggregates metrics from all campaigns containing "BNNYD" in the name.
   *
   * <p><b>Metrics collected:</b>
   *
   * <ul>
   *   <li>spend: Total amount spent on ads (GBP)
   *   <li>add_to_cart: Number of "Add to Cart" actions from Facebook Pixel
   * </ul>
   */
  void sync();
}
