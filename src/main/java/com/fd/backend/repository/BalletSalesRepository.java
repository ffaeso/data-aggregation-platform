package com.fd.backend.repository;

import com.fd.backend.entity.BalletSales;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BalletSalesRepository extends JpaRepository<BalletSales, Long> {

    Optional<BalletSales> findByEventDateAndShowName(LocalDate eventDate, String showName);

    boolean existsByReportDate(LocalDate reportDate);
    Optional<BalletSales> findByReportDate(LocalDate reportDate);

    List<BalletSales> findByDataSource(String dataSource);

    Optional<BalletSales> findTopByDataSourceOrderByReportDateDesc(String dataSource);

    @Query("SELECT MAX(b.eventDate) FROM BalletSales b")
    Optional<LocalDate> findLatestEventDate();

    @Query("SELECT b FROM BalletSales b WHERE b.dataSource = :dataSource ORDER BY b.eventDate DESC")
    List<BalletSales> findByDataSourceOrderByEventDateDesc(@Param("dataSource") String dataSource);

    @Query("SELECT b FROM BalletSales b WHERE b.eventDate BETWEEN :startDate AND :endDate ORDER BY b.eventDate")
    List<BalletSales> findByEventDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}