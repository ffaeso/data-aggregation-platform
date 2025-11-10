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
@Table(name = "ballet_sales_reports")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Builder
public class BalletSalesReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_date", nullable = false, unique = true)
    private LocalDate eventDate;

    @Column(name = "total_sales_quantity", nullable = false)
    private Integer totalSalesQuantity;

    @Column(name = "total_sales_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalSalesValue;

    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ticket_details", columnDefinition = "jsonb")
    private List<TicketDetail> ticketDetails;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class TicketDetail {
        private BigDecimal ticketPrice;
        private Integer soldQuantity;
    }
}