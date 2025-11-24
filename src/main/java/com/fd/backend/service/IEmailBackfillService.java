package com.fd.backend.service;

import com.fd.backend.dto.EmailBackfillResponseDto;

/**
 * Service interface for backfilling ballet sales data from historical emails.
 */
public interface IEmailBackfillService {
    /**
     * Backfills ballet sales data from emails starting from the last CURRENT record date to today.
     * Processes emails concurrently using virtual threads for better performance.
     *
     * @return EmailBackfillResponseDto containing count of processed, skipped records and date range
     * @throws jakarta.mail.MessagingException if there's an error connecting to or reading from email
     */
    EmailBackfillResponseDto backfillEmailsFromLastDate() throws jakarta.mail.MessagingException;
}