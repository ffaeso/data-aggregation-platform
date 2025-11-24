package com.fd.backend.service.impl;

import com.fd.backend.config.EmailConfig;
import com.fd.backend.dto.EmailBackfillResponseDto;
import com.fd.backend.repository.BalletSalesRepository;
import com.fd.backend.service.IEmailBackfillService;
import com.fd.backend.service.helper.EmailProcessingHelper;
import jakarta.mail.*;
import jakarta.mail.search.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
@Order(2)
public class EmailBackfillServiceImpl implements IEmailBackfillService {

    private final EmailConfig emailConfig;
    private final EmailProcessingHelper emailProcessingHelper;
    private final BalletSalesRepository balletSalesRepository;

    public void runBackfillOnStartup() {
        try {
            log.info("=== Starting automatic email backfill on application startup ===");
            EmailBackfillResponseDto result = backfillEmailsFromLastDate();
            log.info("=== Email backfill completed: Processed={}, Skipped={}, From={}, To={} ===",
                    result.processedCount(), result.skippedCount(), result.fromDate(), result.toDate());
        }
        catch (MessagingException e) {
            log.error("Failed to run email backfill on startup: {}", e.getMessage(), e);
        }
    }

    @Override
    public EmailBackfillResponseDto backfillEmailsFromLastDate() throws MessagingException {
        Store store = null;
        Folder salesReportFolder = null;

        AtomicInteger processedCount = new AtomicInteger(0);
        AtomicInteger skippedCount = new AtomicInteger(0);
        List<String> errors = new ArrayList<>();

        log.info("Processing ALL emails from Sales Report label");

        Session session = emailConfig.getMailSession();
        store = session.getStore(emailConfig.getProtocol());
        store.connect(
                emailConfig.getHost(),
                emailConfig.getUsername(),
                emailConfig.getPassword()
        );

        salesReportFolder = store.getFolder("Sales Report");
        if (!salesReportFolder.exists()) {
            log.error("Sales Report label not found!");
            throw new MessagingException("Sales Report label not found in Gmail");
        }

        salesReportFolder.open(Folder.READ_ONLY);

        // get all messages from the label
        Message[] allMessages = salesReportFolder.getMessages();

        log.info("Found {} emails in Sales Report label", allMessages.length);

        List<Message> expectedMessages = filterExpectedEmails(allMessages);

        log.info("Processing {} expected emails using virtual threads", expectedMessages.size());

        processEmailsConcurrently(expectedMessages, processedCount, skippedCount, errors);

        closeConnections(salesReportFolder, store);

        log.info("Email backfill complete. Processed: {}, Skipped: {}, Errors: {}",
                processedCount.get(), skippedCount.get(), errors.size());

        return new EmailBackfillResponseDto(
                true,
                processedCount.get(),
                skippedCount.get(),
                null,
                null,
                errors
        );
    }

    private Message[] searchEmails(Folder inbox, LocalDate lastBackfilledDate) throws MessagingException {
        Date searchFromDate = Date.from(
                lastBackfilledDate.plusDays(1)
                        .atStartOfDay(ZoneId.of("Asia/Kuala_Lumpur"))
                        .toInstant()
        );

        Date searchToDate = Date.from(
                LocalDate.now()
                        .atTime(23, 59, 59)
                        .atZone(ZoneId.of("Asia/Kuala_Lumpur"))
                        .toInstant()
        );

        SearchTerm dateAfterTerm = new ReceivedDateTerm(ComparisonTerm.GE, searchFromDate);
        SearchTerm dateBeforeTerm = new ReceivedDateTerm(ComparisonTerm.LE, searchToDate);
        SearchTerm subjectTerm = new SubjectTerm("Ballet Nights");

        SearchTerm combinedTerm = new AndTerm(
                new AndTerm(dateAfterTerm, dateBeforeTerm),
                subjectTerm
        );

        return inbox.search(combinedTerm);
    }

    private List<Message> filterExpectedEmails(Message[] messages) throws MessagingException {
        List<Message> expectedMessages = new ArrayList<>();
        for (Message message : messages) {
            if (emailProcessingHelper.isExpectedEmail(message)) {
                expectedMessages.add(message);
            }
        }
        return expectedMessages;
    }

    private void processEmailsConcurrently(
            List<Message> messages,
            AtomicInteger processedCount,
            AtomicInteger skippedCount,
            List<String> errors) {

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<EmailProcessingResult>> futures = messages.stream()
                    .map(message -> CompletableFuture.supplyAsync(
                            () -> processEmailSafely(message),
                            executor))
                    .toList();

            List<EmailProcessingResult> results = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();

            aggregateResults(results, processedCount, skippedCount, errors);
        }
    }

    private EmailProcessingResult processEmailSafely(Message message) {
        try {
            boolean processed = emailProcessingHelper.processEmail(message);
            return processed ? createSuccessResult() : createSkippedResult();
        }
        catch (com.fd.backend.exception.ResourceAlreadyExistsException e) {
            log.debug("Skipping duplicate (app check): {}", e.getMessage());
            return createSkippedResult();
        }
        catch (org.springframework.dao.DataIntegrityViolationException e) {
            log.debug("Skipping duplicate (DB constraint): {}", e.getMessage());
            return createSkippedResult();
        }
        catch (Exception e) {
            log.error("Error processing email: {}", e.getMessage());
            return createErrorResult("Error processing email: " + e.getMessage());
        }
    }

    private void aggregateResults(
            List<EmailProcessingResult> results,
            AtomicInteger processedCount,
            AtomicInteger skippedCount,
            List<String> errors) {

        for (EmailProcessingResult result : results) {
            if (result.success) {
                processedCount.incrementAndGet();
            }
            else if (result.skipped) {
                skippedCount.incrementAndGet();
            }
            else if (result.error != null) {
                errors.add(result.error);
            }
        }
    }

    private void closeConnections(Folder inbox, Store store) throws MessagingException {
        if (inbox != null && inbox.isOpen()) {
            inbox.close(false);
        }
        if (store != null && store.isConnected()) {
            store.close();
        }
    }

    private EmailProcessingResult createSuccessResult() {
        return new EmailProcessingResult(true, false, null);
    }

    private EmailProcessingResult createSkippedResult() {
        return new EmailProcessingResult(false, true, null);
    }

    private EmailProcessingResult createErrorResult(String errorMsg) {
        return new EmailProcessingResult(false, false, errorMsg);
    }

    private record EmailProcessingResult(boolean success, boolean skipped, String error) {}
}