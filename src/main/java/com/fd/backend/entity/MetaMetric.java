package com.fd.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.*;

/**
 * Meta (Facebook) Ads daily metrics for all campaigns.
 *
 * <p>Stores daily advertising metrics aggregated by campaign and date.
 */
@Entity
@Table(
    name = "meta_metrics",
    uniqueConstraints = {
      @UniqueConstraint(columnNames = {"campaign_name", "metric_date"})
    })
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Builder
public class MetaMetric {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** Campaign name from Meta Ads Manager */
  @Column(name = "campaign_name", nullable = false)
  private String campaignName;

  /** Date of the metric (YYYY-MM-DD) */
  @Column(name = "metric_date", nullable = false)
  private LocalDate metricDate;

  /** Total amount spent on ads in GBP */
  @Column(name = "spend", nullable = false, precision = 10, scale = 2)
  private BigDecimal spend;

  /** Number of "Add to Cart" actions from Facebook Pixel */
  @Column(name = "add_to_cart", nullable = false)
  private Integer addToCart;
}
