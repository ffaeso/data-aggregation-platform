package com.fd.backend.service;

public interface IGoogleAnalyticsService {
  /**
   * Syncs Google Analytics data with the local database.
   *
   * <p>This method runs as a scheduled task daily at 3am UK time (Europe/London timezone).
   *
   * <p><b>Sync behavior:</b>
   *
   * <ul>
   *   <li>If database is empty: Performs full backfill from 2020-01-01 to today
   *   <li>If database has data: Re-syncs from (latest date - 1 day) to today
   *   <li>Uses UPSERT to update existing records and insert new ones
   * </ul>
   *
   * <p><b>Schedule:</b> Daily at 3am UK time (cron: "0 0 3 * * *", zone: "Europe/London")
   *
   * <p><b>Data accuracy:</b> GA4 has a 24-48 hour processing delay. By re-syncing the last 2
   * days, we capture late-arriving events and ensure historical data is accurate. Today's data may
   * be incomplete (~95%) but gets updated in the next sync.
   */
  void sync();
}
