package com.fd.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "ballet_sales")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Builder
public class BalletSales {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_date", nullable = false, unique = true)
    private LocalDate reportDate;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "show_name", nullable = false)
    private String showName;

    @Column(name = "tickets_sold", nullable = false)
    private Integer ticketsSold;

    @Column(name = "rolling_ticket_sales")
    private Integer rollingTicketSales;

    @Column(name = "daily_revenue", precision = 10, scale = 2)
    private BigDecimal dailyRevenue;

    @Column(name = "rolling_revenue", precision = 10, scale = 2)
    private BigDecimal rollingRevenue;

    @Column(name = "data_source", nullable = false, length = 20)
    private String dataSource;

    // null for LEGACY
    @Column(name = "real_revenue_per_day", precision = 10, scale = 2)
    private BigDecimal realRevenuePerDay;

    // null for LEGACY
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tier_breakdown", columnDefinition = "jsonb")
    private List<TierBreakdown> tierBreakdown;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class TierBreakdown {
        private BigDecimal ticketPrice;
        private Integer sold;
        private BigDecimal value;
    }
}