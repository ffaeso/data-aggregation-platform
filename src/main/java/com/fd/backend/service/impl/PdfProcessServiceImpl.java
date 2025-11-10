package com.fd.backend.service.impl;

import com.fd.backend.dto.PdfUploadResponseDto;
import com.fd.backend.entity.BalletSalesReport;
import com.fd.backend.repository.BalletSalesReportRepository;
import com.fd.backend.service.IPdfProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import technology.tabula.*;
import technology.tabula.extractors.SpreadsheetExtractionAlgorithm;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class PdfProcessServiceImpl implements IPdfProcessService {
    private final BalletSalesReportRepository reportRepository;

    @Transactional
    @Override
    public PdfUploadResponseDto processPdfFile(File pdfFile) {
        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            // extract data from pdf
            Map<String, Object> metrics = extractMetricsFromPage1(document);
            List<BalletSalesReport.TicketDetail> ticketDetails = extractTicketDetailsFromPage2(pdfFile);
            LocalDate eventDate = parseEventDate(metrics);
            Integer totalSalesQty = (Integer) metrics.get("total_sales_qty");
            BigDecimal totalSalesValue = (BigDecimal) metrics.get("total_sales_value");

            // save to db
            BalletSalesReport savedReport = saveToDatabase(
                    eventDate,
                    totalSalesQty,
                    totalSalesValue,
                    ticketDetails
            );

            return new PdfUploadResponseDto(
                    true,
                    "Pdf processed and saved successfully",
                    savedReport.getEventDate(),
                    savedReport.getTotalSalesQuantity(),
                    savedReport.getTotalSalesValue(),
                    savedReport.getId()
            );

        } catch (Exception e) {
            log.error("Error processing pdf file: {}", e.getMessage(), e);
            return new PdfUploadResponseDto(
                    false,
                    "Error processing pdf: " + e.getMessage(),
                    null,
                    null,
                    null,
                    null
            );
        }
    }

    @Transactional
    protected BalletSalesReport saveToDatabase(
            LocalDate eventDate,
            Integer totalSalesQty,
            BigDecimal totalSalesValue,
            List<BalletSalesReport.TicketDetail> ticketDetails) {

        // check if report already exists for this event date
        Optional<BalletSalesReport> existingReport = reportRepository.findByEventDate(eventDate);

        BalletSalesReport report;
        if (existingReport.isPresent()) {
            // update existing
            report = existingReport.get();
            report.setTotalSalesQuantity(totalSalesQty);
            report.setTotalSalesValue(totalSalesValue);
            report.setProcessedAt(LocalDateTime.now());
            report.setTicketDetails(ticketDetails);

            log.warn("Report already exists for {}. Updating...", eventDate);
        } else {
            // create new report
            report = BalletSalesReport.builder()
                    .eventDate(eventDate)
                    .totalSalesQuantity(totalSalesQty)
                    .totalSalesValue(totalSalesValue)
                    .processedAt(LocalDateTime.now())
                    .ticketDetails(ticketDetails)
                    .build();
        }

        report = reportRepository.save(report);
        log.info("Saved report ID: {} with {} ticket details", report.getId(), ticketDetails.size());

        return report;
    }

    private Map<String, Object> extractMetricsFromPage1(PDDocument document) throws IOException {
        Map<String, Object> metrics = new HashMap<>();

        PDFTextStripper stripper = new PDFTextStripper();
        stripper.setStartPage(1);
        stripper.setEndPage(1);
        String text = stripper.getText(document);

        // extract event date
        Pattern eventDatePattern = Pattern.compile("Event Date:\\s*(\\d{2}/\\d{2}/\\d{4})");
        Matcher eventDateMatcher = eventDatePattern.matcher(text);
        if (eventDateMatcher.find()) {
            metrics.put("event_date", eventDateMatcher.group(1));
        }

        // extract total sales
        Pattern totalSalesPattern = Pattern.compile("Total Sales\\s+(\\d+)\\s+£([\\d,]+\\.\\d{2})");
        Matcher totalSalesMatcher = totalSalesPattern.matcher(text);
        if (totalSalesMatcher.find()) {
            metrics.put("total_sales_qty", Integer.parseInt(totalSalesMatcher.group(1)));
            metrics.put("total_sales_value", new BigDecimal(totalSalesMatcher.group(2).replace(",", "")));
        }

        return metrics;
    }

    private List<BalletSalesReport.TicketDetail> extractTicketDetailsFromPage2(File pdfFile) throws IOException {
        List<BalletSalesReport.TicketDetail> ticketDetails = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            SpreadsheetExtractionAlgorithm extractor = new SpreadsheetExtractionAlgorithm();
            PageIterator pageIterator = new ObjectExtractor(document).extract();

            // skip page 1
            if (pageIterator.hasNext()) {
                pageIterator.next();
            }

            // process page 2
            if (pageIterator.hasNext()) {
                Page page = pageIterator.next();
                List<Table> tables = extractor.extract(page);

                if (!tables.isEmpty()) {
                    Table table = tables.getFirst();
                    List<List<RectangularTextContainer>> rows = table.getRows();

                    // find header row
                    int headerIndex = -1;
                    for (int i = 0; i < rows.size(); i++) {
                        List<RectangularTextContainer> row = rows.get(i);
                        if (!row.isEmpty()) {
                            String firstCell = row.getFirst().getText().trim();
                            if (firstCell.contains("Ticket") || firstCell.contains("Price")) {
                                headerIndex = i;
                                break;
                            }
                        }
                    }

                    // extract data rows (ticket price, sold qty from venue col)
                    if (headerIndex != -1 && headerIndex + 1 < rows.size()) {
                        for (int i = headerIndex + 1; i < rows.size(); i++) {
                            List<RectangularTextContainer> row = rows.get(i);

                            if (row.size() >= 2) {
                                BigDecimal ticketPrice = parseBigDecimal(row.getFirst().getText());
                                Integer soldQty = parseInteger(row.get(1).getText());

                                // only add valid rows
                                if (ticketPrice != null && soldQty != null) {
                                    ticketDetails.add(new BalletSalesReport.TicketDetail(
                                            ticketPrice,
                                            soldQty
                                    ));
                                }
                            }
                        }
                    }
                }
            }
        }

        return ticketDetails;
    }

    private LocalDate parseEventDate(Map<String, Object> metrics) {
        String dateStr = (String) metrics.get("event_date");
        if (dateStr != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return LocalDate.parse(dateStr, formatter);
        }
        return LocalDate.now();
    }

    private Integer parseInteger(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(text.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parseBigDecimal(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            String cleaned = text.trim().replace("£", "").replace(",", "");
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}