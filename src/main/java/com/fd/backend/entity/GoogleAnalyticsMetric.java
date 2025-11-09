package com.fd.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "ga_metrics")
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

    @Column(name = "metric_date", nullable = false, unique = true)
    private LocalDate metricDate;
}
