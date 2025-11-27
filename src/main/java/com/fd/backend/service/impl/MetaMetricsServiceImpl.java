package com.fd.backend.service.impl;

import com.facebook.ads.sdk.APIContext;
import com.facebook.ads.sdk.APIException;
import com.facebook.ads.sdk.APINodeList;
import com.facebook.ads.sdk.AdAccount;
import com.facebook.ads.sdk.AdsInsights;
import com.fd.backend.config.MetaConfig;
import com.fd.backend.entity.MetaMetric;
import com.fd.backend.repository.MetaMetricRepository;
import com.fd.backend.service.IMetaMetricsService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.Schedules;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetaMetricsServiceImpl implements IMetaMetricsService {
  // Set to 2023-01-01 to capture all historical campaign data from Meta
  // Meta API only returns metrics for dates when campaigns were actually active
  private static final LocalDate START_DATE = LocalDate.of(2023, 1, 1);

  private final MetaConfig metaConfig;
  private final MetaMetricRepository metaMetricRepository;

  /** Run on startup (5 seconds after app starts) AND daily at 3am EU/London time */
  @Override
  @Schedules({
    @Scheduled(initialDelay = 5000, fixedDelay = Long.MAX_VALUE),
    @Scheduled(cron = "0 0 3 * * *", zone = "Europe/London")
  })
  public void sync() {
    LocalDate latestDate = metaMetricRepository.findLatestMetricDate().orElse(null);

    LocalDate fromDate = (latestDate == null) ? START_DATE : latestDate.minusDays(1);
    LocalDate toDate = LocalDate.now();

    log.info("Starting Meta metrics sync from {} to {}", fromDate, toDate);

    List<MetaMetric> allMetrics = fetchMetricsInChunks(fromDate, toDate);
    log.info("Fetched {} metric records from Meta Marketing API", allMetrics.size());

    allMetrics.forEach(
        metric ->
            metaMetricRepository.upsertMetric(
                metric.getCampaignName(),
                metric.getSpend(),
                metric.getAddToCart(),
                metric.getMetricDate()));

    log.info("Upserted {} metrics from Meta Marketing API into database.", allMetrics.size());
  }

  /**
   * Fetches metrics in 90-day chunks to avoid Meta API limits.
   *
   * <p>Meta's Insights API has limits on date range size when using daily breakdown. This method
   * breaks large date ranges into smaller chunks and fetches them concurrently using virtual
   * threads. Virtual threads are ideal for I/O-bound operations like API calls.
   */
  private List<MetaMetric> fetchMetricsInChunks(LocalDate fromDate, LocalDate toDate) {
    final int CHUNK_SIZE_DAYS = 90;

    // calculate all chunk date ranges upfront
    List<DateRange> chunks = new java.util.ArrayList<>();
    LocalDate chunkStart = fromDate;

    while (!chunkStart.isAfter(toDate)) {
      LocalDate chunkEnd = chunkStart.plusDays(CHUNK_SIZE_DAYS - 1);
      if (chunkEnd.isAfter(toDate)) {
        chunkEnd = toDate;
      }
      chunks.add(new DateRange(chunkStart, chunkEnd));
      chunkStart = chunkEnd.plusDays(1);
    }

    log.info("Fetching Meta metrics in {} chunks using virtual threads", chunks.size());

    // fetch all chunks concurrently using virtual threads
    try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
      // create all futures first (starts all tasks concurrently)
      List<CompletableFuture<List<MetaMetric>>> futures =
          chunks.stream()
              .map(
                  dateRange -> CompletableFuture.supplyAsync(() -> fetchChunk(dateRange), executor))
              .toList();

      // wait for all to complete and flatten results
      return futures.stream().map(CompletableFuture::join).flatMap(List::stream).toList();
    }
  }

  private List<MetaMetric> fetchChunk(DateRange dateRange) {
    log.info("Fetching Meta metrics chunk from {} to {}", dateRange.start, dateRange.end);
    try {
      return fetchMetrics(dateRange.start, dateRange.end);
    } catch (APIException e) {
      log.error(
          "Failed to fetch chunk {} to {}: {}", dateRange.start, dateRange.end, e.getMessage());
      throw new RuntimeException("Meta API error: " + e.getMessage(), e);
    }
  }

  private List<MetaMetric> fetchMetrics(LocalDate fromDate, LocalDate toDate) throws APIException {
    APIContext context = new APIContext(metaConfig.getAccessToken());
    AdAccount adAccount = new AdAccount(metaConfig.getAdAccountId(), context);

    log.info("Fetching Meta metrics from {} to {}", fromDate, toDate);

    // Fetch first page of results
    APINodeList<AdsInsights> insights =
        adAccount
            .getInsights()
            .setTimeRange(buildTimeRange(fromDate, toDate))
            .requestField("spend")
            .requestField("actions")
            .requestField("date_start")
            .requestField("campaign_name")
            .setParam("time_increment", "1")
            .setParam("level", "campaign")
            .execute();

    // collect all results from first page
    List<AdsInsights> allInsights = new java.util.ArrayList<>(insights);
    int pageCount = 1;

    // iterate through all remaining pages
    // nextPage() returns null when there are no more pages
    APINodeList<AdsInsights> nextPageResults = insights.nextPage();
    while (nextPageResults != null && !nextPageResults.isEmpty()) {
      allInsights.addAll(nextPageResults);
      pageCount++;
      log.debug(
          "Fetched page {} of Meta insights (total records so far: {})",
          pageCount,
          allInsights.size());
      nextPageResults = nextPageResults.nextPage();
    }

    log.info("Fetched {} total records from {} pages", allInsights.size(), pageCount);

    return allInsights.stream().map(this::toMetaMetric).toList();
  }

  private String buildTimeRange(LocalDate fromDate, LocalDate toDate) {
    return String.format(
        "{\"since\":\"%s\",\"until\":\"%s\"}", fromDate.toString(), toDate.toString());
  }

  private MetaMetric toMetaMetric(AdsInsights insight) {
    String dateStr = insight.getFieldDateStart();
    LocalDate metricDate = LocalDate.parse(dateStr);

    String campaignName = insight.getFieldCampaignName();

    BigDecimal spend =
        insight.getFieldSpend() != null ? new BigDecimal(insight.getFieldSpend()) : BigDecimal.ZERO;

    Integer addToCart = extractAddToCart(insight);

    return MetaMetric.builder()
        .campaignName(campaignName)
        .metricDate(metricDate)
        .spend(spend)
        .addToCart(addToCart)
        .build();
  }

  private Integer extractAddToCart(AdsInsights insight) {
    if (insight.getFieldActions() == null) {
      return 0;
    }

    return insight.getFieldActions().stream()
        .filter(action -> "add_to_cart".equals(action.getFieldActionType()))
        .findFirst()
        .map(action -> Integer.parseInt(action.getFieldValue()))
        .orElse(0);
  }

  // helper record to store date range pairs for parallel processing
  private record DateRange(LocalDate start, LocalDate end) {}
}
