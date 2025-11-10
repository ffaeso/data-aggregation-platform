package com.fd.backend.repository;

import com.fd.backend.entity.BalletSalesReport;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BalletSalesReportRepository extends JpaRepository<BalletSalesReport, Long> {

    Optional<BalletSalesReport> findByEventDate(LocalDate eventDate);

    boolean existsByEventDate(LocalDate eventDate);

    @Query("SELECT MAX(b.eventDate) FROM BalletSalesReport b")
    Optional<LocalDate> findLatestEventDate();
}