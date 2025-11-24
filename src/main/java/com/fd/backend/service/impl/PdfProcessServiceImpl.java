package com.fd.backend.service.impl;

import com.fd.backend.dto.PdfUploadResponseDto;
import com.fd.backend.entity.BalletSales;
import com.fd.backend.exception.PdfProcessingException;
import com.fd.backend.exception.ResourceAlreadyExistsException;
import com.fd.backend.repository.BalletSalesRepository;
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
    private final BalletSalesRepository balletSalesRepository;

    @Transactional
    @Override
    public PdfUploadResponseDto processPdfFile(File pdfFile, LocalDate reportDate) throws IOException {
        PDDocument document = loadPdfDocument(pdfFile);

        Map<String, Object> metrics = extractMetricsFromPage1(document);
        List<BalletSales.TierBreakdown> tierBreakdown = extractTierBreakdownFromPage2(pdfFile);

        LocalDate eventDate = parseEventDate(metrics);
        String showName = extractShowName(metrics);
        Integer ticketsSold = extractInteger(metrics, "total_sales_qty");
        BigDecimal dailyRevenue = extractBigDecimal(metrics, "total_sales_value");

        closePdfDocument(document);

        BalletSales savedSales = saveToDatabase(
                reportDate,
                eventDate,
                showName,
                ticketsSold,
                dailyRevenue,
                tierBreakdown
        );

        log.info("Successfully processed PDF for report date: {} - event: {} - {}",
                reportDate, eventDate, showName);

        return new PdfUploadResponseDto(
                true,
                "PDF processed and saved successfully",
                savedSales.getEventDate(),
                savedSales.getTicketsSold(),
                savedSales.getDailyRevenue(),
                savedSales.getId()
        );
    }

    @Transactional
    protected BalletSales saveToDatabase(
            LocalDate reportDate,
            LocalDate eventDate,
            String showName,
            Integer ticketsSold,
            BigDecimal dailyRevenue,
            List<BalletSales.TierBreakdown> tierBreakdown) {

        if (balletSalesRepository.existsByReportDate(reportDate)) {
            throw new ResourceAlreadyExistsException(
                    String.format("Record already exists for report date: %s", reportDate));
        }

        BalletSales sales = BalletSales.builder()
                .reportDate(reportDate)
                .eventDate(eventDate)
                .showName(showName)
                .ticketsSold(ticketsSold)
                .dailyRevenue(dailyRevenue)
                .realRevenuePerDay(dailyRevenue)
                .dataSource("CURRENT")
                .tierBreakdown(tierBreakdown)
                .createdAt(LocalDateTime.now())
                .build();

        BalletSales saved = balletSalesRepository.save(sales);
        log.info("Saved sales ID: {} with {} tier breakdown entries",
                saved.getId(), tierBreakdown != null ? tierBreakdown.size() : 0);

        return saved;
    }

    private PDDocument loadPdfDocument(File pdfFile) throws IOException {
        PDDocument document = Loader.loadPDF(pdfFile);
        if (document == null) {
            throw new PdfProcessingException("Failed to load PDF document");
        }
        return document;
    }

    private void closePdfDocument(PDDocument document) throws IOException {
        if (document != null) {
            document.close();
        }
    }

    private Map<String, Object> extractMetricsFromPage1(PDDocument document) throws IOException {
        Map<String, Object> metrics = new HashMap<>();

        PDFTextStripper stripper = new PDFTextStripper();
        stripper.setStartPage(1);
        stripper.setEndPage(1);
        String text = stripper.getText(document);

        if (text == null || text.trim().isEmpty()) {
            throw new PdfProcessingException("No text found on page 1");
        }

        extractShowName(text, metrics);
        extractEventDate(text, metrics);
        extractTotalSales(text, metrics);

        return metrics;
    }

    private void extractShowName(String text, Map<String, Object> metrics) {
        Pattern showNamePattern = Pattern.compile(
                "Event:\\s*([^\\r\\n]+(?:[\\r\\n]+(?!Venue|Agents|Event Date:|Reservations)[^\\r\\n:]+)*)"
        );
        Matcher showNameMatcher = showNamePattern.matcher(text);

        if (showNameMatcher.find()) {
            String showName = showNameMatcher.group(1)
                    .replaceAll("[\\r\\n]+", " ")
                    .replaceAll("\\s+", " ")
                    .trim();
            metrics.put("show_name", showName);
            log.info("Extracted show name: '{}'", showName);
        }
        else {
            log.warn("Show name not found in PDF, using default");
            metrics.put("show_name", "Ballet Nights");
        }
    }

    private void extractEventDate(String text, Map<String, Object> metrics) {
        Pattern eventDatePattern = Pattern.compile("Event Date:\\s*(\\d{2}/\\d{2}/\\d{4})");
        Matcher eventDateMatcher = eventDatePattern.matcher(text);

        if (eventDateMatcher.find()) {
            metrics.put("event_date", eventDateMatcher.group(1));
        }
        else {
            throw new PdfProcessingException("Event date not found in PDF");
        }
    }

    private void extractTotalSales(String text, Map<String, Object> metrics) {
        Pattern totalSalesPattern = Pattern.compile("Total Sales\\s+(\\d+)\\s+£([\\d,]+\\.\\d{2})");
        Matcher totalSalesMatcher = totalSalesPattern.matcher(text);

        if (totalSalesMatcher.find()) {
            metrics.put("total_sales_qty", Integer.parseInt(totalSalesMatcher.group(1)));
            metrics.put("total_sales_value", new BigDecimal(totalSalesMatcher.group(2).replace(",", "")));
        }
        else {
            throw new PdfProcessingException("Total sales data not found in PDF");
        }
    }

    private List<BalletSales.TierBreakdown> extractTierBreakdownFromPage2(File pdfFile) throws IOException {
        List<BalletSales.TierBreakdown> tierBreakdown = new ArrayList<>();

        PDDocument document = loadPdfDocument(pdfFile);
        SpreadsheetExtractionAlgorithm extractor = new SpreadsheetExtractionAlgorithm();
        PageIterator pageIterator = new ObjectExtractor(document).extract();

        if (pageIterator.hasNext()) {
            pageIterator.next();
        }

        if (!pageIterator.hasNext()) {
            closePdfDocument(document);
            throw new PdfProcessingException("Page 2 not found in PDF");
        }

        Page page = pageIterator.next();
        List<Table> tables = extractor.extract(page);

        if (tables.isEmpty()) {
            closePdfDocument(document);
            throw new PdfProcessingException("No tables found on page 2");
        }

        Table table = tables.getFirst();
        int headerIndex = findHeaderRow(table);
        extractTierData(table, headerIndex, tierBreakdown);

        closePdfDocument(document);

        return tierBreakdown;
    }

    private int findHeaderRow(Table table) {
        List<List<RectangularTextContainer>> rows = table.getRows();

        for (int i = 0; i < rows.size(); i++) {
            List<RectangularTextContainer> row = rows.get(i);
            if (!row.isEmpty()) {
                String firstCell = row.getFirst().getText().trim();
                if (firstCell.contains("Ticket") || firstCell.contains("Price")) {
                    return i;
                }
            }
        }

        throw new PdfProcessingException("Header row not found in table");
    }

    private void extractTierData(Table table, int headerIndex, List<BalletSales.TierBreakdown> tierBreakdown) {
        List<List<RectangularTextContainer>> rows = table.getRows();

        if (headerIndex + 1 >= rows.size()) {
            return;
        }

        for (int i = headerIndex + 1; i < rows.size(); i++) {
            List<RectangularTextContainer> row = rows.get(i);

            if (row.size() >= 3) {
                BigDecimal ticketPrice = parseBigDecimal(row.get(0).getText());
                Integer sold = parseInteger(row.get(1).getText());
                BigDecimal value = parseBigDecimal(row.get(2).getText());

                if (ticketPrice != null && sold != null && sold > 0 && value != null) {
                    tierBreakdown.add(new BalletSales.TierBreakdown(ticketPrice, sold, value));
                }
            }
        }
    }

    private LocalDate parseEventDate(Map<String, Object> metrics) {
        String dateStr = (String) metrics.get("event_date");

        if (dateStr == null) {
            throw new PdfProcessingException("Event date is missing from extracted metrics");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return LocalDate.parse(dateStr, formatter);
    }

    private String extractShowName(Map<String, Object> metrics) {
        String showName = (String) metrics.get("show_name");
        return showName != null ? showName : "Ballet Nights";
    }

    private Integer extractInteger(Map<String, Object> metrics, String key) {
        Object value = metrics.get(key);

        if (value == null) {
            throw new PdfProcessingException(String.format("%s is missing from extracted metrics", key));
        }

        if (!(value instanceof Integer)) {
            throw new PdfProcessingException(String.format("Invalid type for %s", key));
        }

        return (Integer) value;
    }

    private BigDecimal extractBigDecimal(Map<String, Object> metrics, String key) {
        Object value = metrics.get(key);

        if (value == null) {
            throw new PdfProcessingException(String.format("%s is missing from extracted metrics", key));
        }

        if (!(value instanceof BigDecimal)) {
            throw new PdfProcessingException(String.format("Invalid type for %s", key));
        }

        return (BigDecimal) value;
    }

    private Integer parseInteger(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        String cleaned = text.trim().replace(",", "");
        return Integer.parseInt(cleaned);
    }

    private BigDecimal parseBigDecimal(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        String cleaned = text.trim().replace("£", "").replace(",", "");
        return new BigDecimal(cleaned);
    }
}