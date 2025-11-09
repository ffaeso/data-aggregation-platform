package com.fd.backend.repository;

import com.fd.backend.entity.GoogleAnalyticsMetric;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GoogleAnalyticsMetricRepository extends JpaRepository<GoogleAnalyticsMetric, Long> {
    GoogleAnalyticsMetric findByMetricDate(LocalDate metricDate);
}
