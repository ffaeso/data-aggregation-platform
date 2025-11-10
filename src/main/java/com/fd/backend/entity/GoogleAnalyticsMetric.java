package com.fd.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;

@Entity
@Table(
    name = "ga_metrics",
    uniqueConstraints = @UniqueConstraint(columnNames = {"page_path", "metric_date"}))
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Builder
public class GoogleAnalyticsMetric {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "new_users", nullable = false)
  private Integer newUsers;

  @Column(name = "total_users", nullable = false)
  private Integer totalUsers;

  @Column(name = "page_path")
  private String pagePath;

  @Column(name = "metric_date", nullable = false)
  private LocalDate metricDate;
}
