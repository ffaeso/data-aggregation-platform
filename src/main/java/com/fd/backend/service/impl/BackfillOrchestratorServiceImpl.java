package com.fd.backend.service.impl;

import com.fd.backend.repository.BalletSalesRepository;
import com.fd.backend.service.IBackfillOrchestratorService;
import com.fd.backend.service.IEmailBackfillService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class BackfillOrchestratorServiceImpl implements IBackfillOrchestratorService {

    private final BalletSalesRepository balletSalesRepository;
    private final IEmailBackfillService emailBackfillService;

    @PostConstruct
    @Override
    public void checkAndBackfillIfNeeded() {
        log.info("=== Checking if backfill is needed ===");

        // get most recent report date from CURRENT data
        LocalDate latestReportDate = balletSalesRepository
                .findTopByDataSourceOrderByReportDateDesc("CURRENT")
                .map(sales -> sales.getReportDate())
                .orElse(null);

        if (latestReportDate == null) {
            log.info("No existing data found. Running full backfill...");
            runBackfill();
            return;
        }

        LocalDate yesterday = LocalDate.now().minusDays(1);

        log.info("Latest report date in database: {}", latestReportDate);
        log.info("Yesterday's date: {}", yesterday);

        if (latestReportDate.isBefore(yesterday)) {
            long daysBehind = java.time.temporal.ChronoUnit.DAYS.between(latestReportDate, yesterday);
            log.warn("Database is {} days behind. Running backfill...", daysBehind);
            runBackfill();
        }
        else {
            log.info("Database is up to date. Email monitor will handle daily updates.");
        }

        log.info("=== Backfill check complete ===");
    }

    private void runBackfill() {
        try {
            emailBackfillService.backfillEmailsFromLastDate();
        }
        catch (Exception e) {
            log.error("Backfill failed: {}", e.getMessage(), e);
        }
    }
}