package com.fd.backend.dto;

import com.fd.backend.entity.GoogleAnalyticsMetric;
import com.fd.backend.entity.MetaMetric;
import org.springframework.data.domain.Page;

public record ShowMetricsDto(
    Long showId,
    String showName,
    String showDescription,
    Page<GoogleAnalyticsMetric> gaMetrics,
    Page<MetaMetric> metaMetrics) {}
