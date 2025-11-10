package com.fd.backend.service.impl;

import com.fd.backend.config.GoogleAnalyticsConfig;
import com.fd.backend.entity.GoogleAnalyticsMetric;
import com.fd.backend.repository.GoogleAnalyticsMetricRepository;
import com.fd.backend.service.IGoogleAnalyticsService;
import com.google.analytics.data.v1beta.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleAnalyticsServiceImpl implements IGoogleAnalyticsService {
  private static final LocalDate GA_START_DATE = LocalDate.of(2020, 1, 1);
  private final GoogleAnalyticsMetricRepository googleAnalyticsMetricRepository;
  private final BetaAnalyticsDataClient analyticsDataClient;
  private final GoogleAnalyticsConfig analyticsConfig;

  @Override
  /**
   * Run on startup after 5 seconds, then follow cronjob
   *
   * <p>3am EU/London time daily
   */
  @PostConstruct
  @Scheduled(cron = "0 0 3 * * *", zone = "Europe/London")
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
            .build();
    RunReportResponse response = analyticsDataClient.runReport(request);

    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");

    List<GoogleAnalyticsMetric> metrics =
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

    log.info("Fetched {} metric records from Google Analytics", metrics.size());
    return metrics;
  }
}
