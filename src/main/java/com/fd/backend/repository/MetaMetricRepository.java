package com.fd.backend.repository;

import com.fd.backend.entity.MetaMetric;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface MetaMetricRepository extends JpaRepository<MetaMetric, Long> {
  @Query("SELECT MAX(m.metricDate) FROM MetaMetric m")
  Optional<LocalDate> findLatestMetricDate();

  @Query(
      "SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END FROM MetaMetric m WHERE m.campaignName = :campaignName")
  boolean existsByCampaignName(@Param("campaignName") String campaignName);

  Page<MetaMetric> findByCampaignNameIsIn(Set<String> campaignNames, Pageable pageable);

  List<MetaMetric> findByCampaignNameIsIn(Set<String> campaignNames);

  @Query(
      value =
          """
          SELECT campaign_name
          FROM (
              SELECT DISTINCT campaign_name
              FROM meta_metrics
              WHERE campaign_name ILIKE CONCAT('%', :input, '%')
          ) AS distinct_campaigns
          ORDER BY
              CASE WHEN campaign_name ILIKE CONCAT(:input, '%') THEN 0 ELSE 1 END,
              LENGTH(campaign_name),
              campaign_name
          LIMIT 50
          """,
      nativeQuery = true)
  List<String> getCampaignNameSuggestions(@Param("input") String input);

  /**
   * Upserts (INSERT or UPDATE) a Meta metric using PostgreSQL's ON CONFLICT clause.
   *
   * <p>If a record with the same campaign_name and metric_date exists, it updates the spend and
   * add_to_cart values. Otherwise, it inserts a new record.
   *
   * @param campaignName The campaign name
   * @param spend The amount spent in GBP
   * @param addToCart The number of add to cart actions
   * @param metricDate The metric date
   */
  @Modifying
  @Transactional
  @Query(
      value =
          """
      INSERT INTO meta_metrics (campaign_name, spend, add_to_cart, metric_date)
      VALUES (:campaignName, :spend, :addToCart, :metricDate)
      ON CONFLICT (campaign_name, metric_date)
      DO UPDATE SET
          spend = EXCLUDED.spend,
          add_to_cart = EXCLUDED.add_to_cart
      """,
      nativeQuery = true)
  void upsertMetric(
      @Param("campaignName") String campaignName,
      @Param("spend") BigDecimal spend,
      @Param("addToCart") Integer addToCart,
      @Param("metricDate") LocalDate metricDate);
}
