package com.fd.backend.service.impl;

import com.fd.backend.config.GoogleAnalyticsConfig;
import com.fd.backend.entity.GoogleAnalyticsMetric;
import com.fd.backend.repository.GoogleAnalyticsMetricRepository;
import com.fd.backend.service.IGoogleAnalyticsService;
import com.google.analytics.data.v1beta.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.Schedules;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleAnalyticsServiceImpl implements IGoogleAnalyticsService {
  // Set to 2023-01-01 to capture all historical data from Google Analytics
  private static final LocalDate GA_START_DATE = LocalDate.of(2023, 1, 1);
  private final GoogleAnalyticsMetricRepository googleAnalyticsMetricRepository;
  private final BetaAnalyticsDataClient analyticsDataClient;
  private final GoogleAnalyticsConfig analyticsConfig;

  /**
   * Run on startup (5 seconds after app starts) AND daily at 3am EU/London time
   */
  @Override
  @Schedules({
    @Scheduled(initialDelay = 5000, fixedDelay = Long.MAX_VALUE),
    @Scheduled(cron = "0 0 3 * * *", zone = "Europe/London")
  })
  public void sync() {
    LocalDate endDate = LocalDate.now();

    // check latest date in database and sync from last 2 days to capture late-arriving GA4 events
    LocalDate startDate =
        googleAnalyticsMetricRepository
            .findLatestMetricDate()
            .map(date -> date.minusDays(1))
            .orElse(GA_START_DATE);

    log.info(
        startDate.equals(GA_START_DATE)
            ? "Starting Google Analytics backfill from {} to {}"
            : "Starting Google Analytics sync from {} to {}",
        startDate,
        endDate);

    List<GoogleAnalyticsMetric> metrics = fetchMetrics(startDate, endDate);

    metrics.forEach(
        metric -> {
          googleAnalyticsMetricRepository.upsertMetric(
              metric.getNewUsers(),
              metric.getTotalUsers(),
              metric.getPagePath(),
              metric.getMetricDate());
        });

    log.info("Upserted {} metrics from Google Analytics into database.", metrics.size());
  }

  private List<GoogleAnalyticsMetric> fetchMetrics(LocalDate startDate, LocalDate endDate) {
    log.info("Fetching Google Analytics metrics from {} to {}", startDate, endDate);

    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
    List<GoogleAnalyticsMetric> allMetrics = new java.util.ArrayList<>();

    final int PAGE_SIZE = 10000; // GA4 API default limit
    int offset = 0;
    int pageCount = 0;

    while (true) {
      // Build request with pagination
      RunReportRequest request =
          RunReportRequest.newBuilder()
              .setProperty(analyticsConfig.getPropertyId())
              .addDateRanges(
                  DateRange.newBuilder()
                      .setStartDate(startDate.toString())
                      .setEndDate(endDate.toString())
                      .build())
              .addDimensions(Dimension.newBuilder().setName("date").build())
              .addDimensions(Dimension.newBuilder().setName("pagePath").build())
              .addMetrics(Metric.newBuilder().setName("newUsers").build())
              .addMetrics(Metric.newBuilder().setName("totalUsers").build())
              .setLimit(PAGE_SIZE)
              .setOffset(offset)
              .build();

      RunReportResponse response = analyticsDataClient.runReport(request);
      pageCount++;

      // Convert rows to metrics
      List<GoogleAnalyticsMetric> pageMetrics =
          response.getRowsList().stream()
              .map(
                  row -> {
                    var newUsers = Integer.parseInt(row.getMetricValues(0).getValue());
                    var totalUsers = Integer.parseInt(row.getMetricValues(1).getValue());
                    var metricDate = LocalDate.parse(row.getDimensionValues(0).getValue(), dtf);
                    var pagePath = row.getDimensionValues(1).getValue();
                    return GoogleAnalyticsMetric.builder()
                        .newUsers(newUsers)
                        .totalUsers(totalUsers)
                        .metricDate(metricDate)
                        .pagePath(pagePath)
                        .build();
                  })
              .toList();

      allMetrics.addAll(pageMetrics);

      // Check if we've fetched all data
      if (pageMetrics.size() < PAGE_SIZE) {
        // Last page (incomplete page means no more data)
        break;
      }

      log.debug("Fetched page {} from GA (total records so far: {})", pageCount, allMetrics.size());
      offset += PAGE_SIZE;
    }

    log.info("Fetched {} total records from {} pages from Google Analytics", allMetrics.size(), pageCount);
    return allMetrics;
  }
}
