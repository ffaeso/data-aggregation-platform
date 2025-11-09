package com.fd.backend.service.impl;

import com.fd.backend.config.GoogleAnalyticsConfig;
import com.fd.backend.dto.GoogleAnalyticsMetricDto;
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
  public List<GoogleAnalyticsMetricDto> fetchHistoricalMetrics() {
    LocalDate endDate = LocalDate.now();
    log.info(
        "Fetching all historical Google Analytics metrics from {} to {}", GA_START_DATE, endDate);

    RunReportRequest request =
        RunReportRequest.newBuilder()
            .setProperty(analyticsConfig.getPropertyId())
            .addDateRanges(
                DateRange.newBuilder()
                    .setStartDate(GA_START_DATE.toString())
                    .setEndDate(endDate.toString())
                    .build())
            .addDimensions(Dimension.newBuilder().setName("date").build())
            .addMetrics(Metric.newBuilder().setName("newUsers").build())
            .addMetrics(Metric.newBuilder().setName("totalUsers").build())
            .build();
    RunReportResponse response = analyticsDataClient.runReport(request);

    // DEBUG: Log metric headers to see what we're actually getting
    log.info("Metric headers from API:");
    response.getMetricHeadersList().forEach(header ->
        log.info("  - {}", header.getName())
    );

    // DEBUG: Log first 3 rows to see actual data
    log.info("First 3 rows of data:");
    response.getRowsList().stream().limit(3).forEach(row -> {
        log.info("  Date: {}, Metric[0]: {}, Metric[1]: {}",
            row.getDimensionValues(0).getValue(),
            row.getMetricValues(0).getValue(),
            row.getMetricValues(1).getValue()
        );
    });

    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");

    List<GoogleAnalyticsMetricDto> metrics =
        response.getRowsList().stream()
            .map(
                row ->
                    new GoogleAnalyticsMetricDto(
                        Integer.parseInt(row.getMetricValues(0).getValue()),
                        Integer.parseInt(row.getMetricValues(1).getValue()),
                        LocalDate.parse(row.getDimensionValues(0).getValue(), dtf).toString()))
            .toList();

    log.info("Fetched {} metric records from Google Analytics", metrics.size());
    return metrics;
  }

  @Override
  public void backfill() {
    log.info("Attempting backfill of all Google Analytics metrics");

    List<GoogleAnalyticsMetricDto> metrics = fetchHistoricalMetrics();

    List<GoogleAnalyticsMetric> entities =
        metrics.stream()
            .map(
                dto ->
                    GoogleAnalyticsMetric.builder()
                        .metricDate(LocalDate.parse(dto.date()))
                        .newUsers(dto.newUsers())
                        .totalUsers(dto.totalUsers())
                        .build())
            .toList();

    var savedEntities = googleAnalyticsMetricRepository.saveAll(entities);

    log.info("Backfill completed. Saved {} records to database", savedEntities.size());
  }

  @Override
  public void syncFromLatestUpdate() {
    throw new UnsupportedOperationException("Not supported yet.");
  }
}
