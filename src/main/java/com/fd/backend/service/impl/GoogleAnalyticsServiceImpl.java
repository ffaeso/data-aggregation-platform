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
  public void sync() {
    LocalDate endDate = LocalDate.now();

    // check if we have any data
    LocalDate startDate =
        googleAnalyticsMetricRepository
            .findLatestMetricDate()
            .map(date -> date.plusDays(1))
            .orElse(GA_START_DATE);

    log.info(
        startDate.equals(GA_START_DATE)
            ? "Starting Google Analytics backfill from {}"
            : "Starting Google Analytics sync from {} to {}",
        startDate,
        endDate);

    if (startDate.isAfter(endDate)) {
      log.info("Database already up-to-date. No sync will be performed.");
      return;
    }

    List<GoogleAnalyticsMetric> metrics = fetchMetrics(startDate, endDate);

    googleAnalyticsMetricRepository.saveAll(metrics);

    log.info("Saved {} metrics from Google Analytics into database.", metrics.size());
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
                  return GoogleAnalyticsMetric.builder()
                      .newUsers(newUsers)
                      .totalUsers(totalUsers)
                      .metricDate(metricDate)
                      .build();
                })
            .toList();

    log.info("Fetched {} metric records from Google Analytics", metrics.size());
    return metrics;
  }
}
