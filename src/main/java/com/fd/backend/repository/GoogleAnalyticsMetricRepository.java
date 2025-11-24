package com.fd.backend.repository;

import com.fd.backend.entity.GoogleAnalyticsMetric;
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
public interface GoogleAnalyticsMetricRepository
    extends JpaRepository<GoogleAnalyticsMetric, Long> {
  @Query("SELECT MAX(g.metricDate) FROM GoogleAnalyticsMetric g")
  Optional<LocalDate> findLatestMetricDate();

  @Query(
      "SELECT CASE WHEN COUNT(g) > 0 THEN true ELSE false END FROM GoogleAnalyticsMetric g WHERE g.pagePath = :pagePath")
  boolean existsByPagePath(@Param("pagePath") String pagePath);

  Page<GoogleAnalyticsMetric> findByPagePathIsIn(Set<String> pagePaths, Pageable pageable);

  List<GoogleAnalyticsMetric> findByPagePathIsIn(Set<String> pagePaths);

  @Query(
      value =
          """
            SELECT page_path
            FROM (
                SELECT DISTINCT page_path
                FROM ga_metrics
                WHERE page_path ILIKE CONCAT('%', :input, '%')
            ) AS distinct_paths
            ORDER BY
                CASE WHEN page_path ILIKE CONCAT(:input, '%') THEN 0 ELSE 1 END,
                LENGTH(page_path),
                page_path
            LIMIT 50
          """,
      nativeQuery = true)
  List<String> getPagePathSuggestions(@Param("input") String input);

  /**
   * Upserts (INSERT or UPDATE) a Google Analytics metric using PostgreSQL's ON CONFLICT clause.
   *
   * <p>If a record with the same (page_path, metric_date) exists, it updates the metric values.
   * Otherwise, it inserts a new record.
   *
   * @param newUsers The number of new users
   * @param totalUsers The total number of users
   * @param pagePath The page path
   * @param metricDate The metric date
   */
  @Modifying
  @Transactional
  @Query(
      value =
          """
      INSERT INTO ga_metrics (new_users, total_users, page_path, metric_date)
      VALUES (:newUsers, :totalUsers, :pagePath, :metricDate)
      ON CONFLICT (page_path, metric_date)
      DO UPDATE SET
          new_users = EXCLUDED.new_users,
          total_users = EXCLUDED.total_users
      """,
      nativeQuery = true)
  void upsertMetric(
      @Param("newUsers") Integer newUsers,
      @Param("totalUsers") Integer totalUsers,
      @Param("pagePath") String pagePath,
      @Param("metricDate") LocalDate metricDate);
}
