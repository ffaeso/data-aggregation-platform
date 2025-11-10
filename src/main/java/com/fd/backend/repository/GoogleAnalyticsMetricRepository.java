package com.fd.backend.repository;

import com.fd.backend.entity.GoogleAnalyticsMetric;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface GoogleAnalyticsMetricRepository
    extends JpaRepository<GoogleAnalyticsMetric, Long> {
  @Query("SELECT MAX(g.metricDate) FROM GoogleAnalyticsMetric g")
  Optional<LocalDate> findLatestMetricDate();
}
